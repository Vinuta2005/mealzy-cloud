'use strict';
// Local tile display requires an explicit click. Geoapify remains independently gated.
let leafletReady;
function leaflet(){
 return leafletReady??=(async()=>{
  const css=document.createElement('link');css.rel='stylesheet';css.href=assets+'leaflet.css';document.head.append(css);
  await loadFile('leaflet.js');
 })();
}
const simulated=script.dataset.demo==='true';
const endpoint=(op,args={})=>base+'geo?'+new URLSearchParams({op,...args});
const online=fetch(endpoint('enabled')).then(async r=>{
 if(r.status!==204)return false;
 await leaflet();return true;
}).catch(()=>false);
const cache=new Map();
const geo={
 async get(op,args){
  if(!await online)throw Error('Maps disabled');
  const url=endpoint(op,args),entry=cache.get(url);
  if(entry&&entry.until>Date.now())return entry.data;
  const r=await fetch(url);
  if(!r.ok)throw Error('Request unavailable');
  const data=(await r.json()).features;
  if(cache.size>=30)cache.delete(cache.keys().next().value);
  cache.set(url,{data,until:Date.now()+(op==='route'?60000:180000)});
  return data;
 }
};
let nextTile=0;
function chart(node){
 let map,layer,path,osm=false,current=[];
 const notice=document.createElement('small');notice.setAttribute('role','status');node.after(notice);
 toggleReady();
 function toggleReady(){notice.textContent='Show streets shares the map area with OpenFreeMap.';}
 const toggle=document.createElement('button');
 toggle.type='button';toggle.className='btn sm';toggle.textContent='Show streets';
 toggle.hidden=true;node.before(toggle);
 toggle.onclick=async()=>{
  if(osm){
   if(map)map.remove();map=null;osm=false;node.style.display='';notice.textContent='';
   toggle.textContent='Show streets';draw(current);return;
  }
  try{
   await leaflet();
   if(!window.maplibregl) {
    const css=document.createElement('link');css.rel='stylesheet';css.href=assets+'maplibre-gl.css';document.head.append(css);
    await loadFile('maplibre-gl.js');
   }
   if(!L.maplibreGL)await loadFile('leaflet-maplibre-gl.js');
   if(!document.createElement('canvas').getContext('webgl2'))throw Error('WebGL unavailable');
   osm=true;toggle.textContent='Hide streets';node.replaceChildren();
   await draw(current);
  }catch{notice.textContent='Street map unavailable. Manual entry and saved pins still work.'}
 };
 async function draw(points,route){
  current=points;
  const valid=points.filter(([label,p])=>p&&p[0]!=null);
  const external=await online;
  toggle.hidden=external||(!valid.length&&!osm);
  if(!external&&!osm){
   node.replaceChildren();
   if(!valid.length)return;
   // Relative local projection for short urban distances. No invented roads or travel times.
   const caption=document.createElement('small');
   caption.textContent=(simulated?'SIMULATED · ':'')+'Relative positions · north up · no street data';
   node.append(caption);
   const cos=Math.cos(valid[0][1][0]*Math.PI/180);
   const xs=valid.map(([,p])=>p[1]*cos),ys=valid.map(([,p])=>p[0]);
   const mid=arr=>(Math.max(...arr)+Math.min(...arr))/2;
   const span=Math.max(.001,Math.max(...xs)-Math.min(...xs),Math.max(...ys)-Math.min(...ys));
   valid.forEach(([label,p],i)=>{
    const marker=document.createElement('span');marker.textContent=label;
    marker.style.left=(50+55*(xs[i]-mid(xs))/span)+'%';
    marker.style.top=(54-55*(ys[i]-mid(ys))/span)+'%';
    marker.title=p.slice(0,2).join(', ');node.append(marker);
   });
   return;
  }
  if(!valid.length){if(map){map.remove();map=null}node.replaceChildren();node.style.display='';return;}
  if(!map){
   node.style.display='block';map=L.map(node);
   const Tiles=L.TileLayer.extend({createTile(coords,done){
    const img=document.createElement('img');
    img.onload=()=>done(null,img);img.onerror=()=>done(new Error('Tile unavailable'),img);
    nextTile=Math.max(Date.now(),nextTile)+330;
    setTimeout(()=>{if(img.isConnected)img.src=this.getTileUrl(coords)},nextTile-Date.now());
    return img;
   }});
   if(osm){
    map.setView(valid[0][1],15);
    L.maplibreGL({style:'https://tiles.openfreemap.org/styles/liberty',attribution:'<a href="https://openfreemap.org">OpenFreeMap</a> © <a href="https://openmaptiles.org/">OpenMapTiles</a> © <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'}).addTo(map);
    map.getPane('overlayPane').style.zIndex=450;
   }else new Tiles(base+'geo?op=tile&tile={z}/{x}/{y}',{maxZoom:19,attribution:'<a href="https://www.geoapify.com/">Powered by Geoapify</a> · <a href="https://www.openstreetmap.org/copyright">© OpenStreetMap</a>'}).addTo(map);
   layer=L.layerGroup().addTo(map);
  }
  layer.clearLayers();
  for(const [label,p] of valid)L.circleMarker(p,{radius:8,color:label==='Courier'?'#124cbc':'#cf4600',fillOpacity:.9}).bindTooltip(label,{permanent:true}).addTo(layer);
  if(route!==undefined){if(path)path.remove();path=route?L.geoJSON(route.geometry).addTo(map):null;}
  if(!map.getZoom()||valid.some(x=>!map.getBounds().contains(x[1])))map.fitBounds(valid.map(x=>x[1]),{padding:[35,35],maxZoom:16});
 }
 return draw;
}
function gpsError(e){
 if(e.code===3)return 'Location timed out. Try outdoors or enter coordinates manually.';
 return e.code===1?'GPS permission denied. Allow location access in your browser to share.':'GPS unavailable. Check your connection and location settings.';
}
function button(parent,label,action){
 const b=document.createElement('button');b.type='button';b.className='btn sm';b.textContent=label;b.onclick=action;parent.append(b);return b;
}
function setup(el){
 const {id,pin,ride}=el.dataset;
 const url=base+'location?'+new URLSearchParams({id,type:pin||'live'});
 async function data(body){
  const options=body?{method:'POST',body:new URLSearchParams({...body,csrfToken:script.dataset.token})}:{};
  const r=await fetch(url,options);
  if(!r.ok)throw Error(r.status===403?'Tracking unavailable. Check order status and sign-in.':r.status===409?'Pin locked during active orders.':'Connection unavailable. Please retry.');
  return r.json();
 }
 el.className=pin?'pin':'ride';
 el.innerHTML='<strong></strong><div class="tools"></div><output aria-live="polite"></output><div class="map"></div><p class="estimate"></p>';
 const tools=el.querySelector('.tools'),out=el.querySelector('output'),draw=chart(el.querySelector('.map')),eta=el.querySelector('.estimate');
 el.querySelector('strong').textContent=(simulated?'SIMULATED · ':'')+(pin?'Location pin':'Delivery tracking');
 if(pin){
  tools.innerHTML='<input aria-label="Latitude" type="number" min="-90" max="90" step="any" placeholder="Latitude"><input aria-label="Longitude" type="number" min="-180" max="180" step="any" placeholder="Longitude">';
  const [x,y]=tools.querySelectorAll('input');
  function set(p,msg){
   if(p[0]==null)return;
   x.value=Number(p[0]).toFixed(6);y.value=Number(p[1]).toFixed(6);
   draw([[msg.startsWith('Current')?'Current position':'Pin',p]]);out.textContent=msg;
  }
  data().then(p=>{if(!x.value&&!y.value)set(p,'Saved pin')}).catch(e=>out.textContent=e.message);
  button(tools,'Use my GPS',()=>{
   if(!isSecureContext){out.textContent='Location requires HTTPS or localhost.';return;}
   if(!navigator.geolocation){out.textContent='Location unsupported. Enter coordinates manually.';return;}
   out.textContent='Requesting your current location…';
   navigator.geolocation.getCurrentPosition(async f=>{
    const p=[f.coords.latitude,f.coords.longitude];
    set(p,'Current position · accuracy ±'+Math.round(f.coords.accuracy)+' m. Check the pin before saving.');
    if(await online)try{out.textContent=(await geo.get('reverse',{p}))[0].properties.formatted}catch{}
   },e=>out.textContent=gpsError(e),{timeout:15000,maximumAge:0,enableHighAccuracy:true});
  });
  button(tools,'Save pin',async()=>{
   if(!x.value||!y.value||!x.checkValidity()||!y.checkValidity()){out.textContent='Enter a valid latitude and longitude.';return;}
   try{set(await data({lat:x.value,lon:y.value}),'Pin saved')}catch(e){out.textContent=e.message}
  });
  online.then(ok=>{
   if(!ok){eta.textContent='Save a pin using GPS or manual coordinates. Show streets shares the visible area with OpenFreeMap. No routing is enabled.';return;}
   const input=document.createElement('input'),list=document.createElement('div');
   input.placeholder='Search address';input.type='search';tools.prepend(input);tools.append(list);
   let timer;
   async function find(op){
    const q=input.value.trim();list.replaceChildren();if(q.length<3)return;
    try{
     const matches=await geo.get(op,{q});
     if(input.value.trim()!==q)return;
     if(!matches.length)out.textContent='No matching address. Check the spelling.';
     for(const {properties:p} of matches)button(list,p.formatted,()=>{set([p.lat,p.lon],p.formatted);list.replaceChildren()});
    }catch{out.textContent='Search unavailable. Enter coordinates manually.'}
   }
   input.oninput=()=>{clearTimeout(timer);timer=setTimeout(()=>find('search'),650)};
   button(tools,'Look up',()=>find('lookup'));
  });
  return;
 }
 let watch=null,timer,last=0,routeTime=0,origin,ws;
 const message=document.createElement('p');tools.after(message);
 function stop(){
  if(watch!==null)navigator.geolocation.clearWatch(watch);
  watch=null;clearInterval(timer);message.textContent='Sharing stopped. The last fix expires within 45 seconds.';
 }
 if(simulated && ride==='partner'){
  button(tools,'SIMULATED · Send test position',async()=>{
   try{await data({lat:18.512,lon:73.852,time:Date.now()});refresh()}catch(e){message.textContent=e.message}
  });
 }
 if(ride==='partner'&&!simulated){
  button(tools,'Share live GPS',()=>{
   if(watch!==null)return;
   if(!isSecureContext||!navigator.geolocation){message.textContent='GPS requires a supported browser on localhost or HTTPS.';return;}
   message.textContent='Waiting for GPS permission…';
   let fix;
   async function send(){
    if(watch===null||!fix||Date.now()-fix.timestamp>30000)return;
    try{await data({lat:fix.coords.latitude,lon:fix.coords.longitude,time:Math.round(fix.timestamp)});message.textContent='Sharing GPS · accuracy ±'+Math.round(fix.coords.accuracy)+' m';refresh()}
    catch(e){message.textContent=e.message}
   }
   watch=navigator.geolocation.watchPosition(f=>{fix=f;if(Date.now()-last>5000){last=Date.now();send()}},e=>{stop();message.textContent=gpsError(e)},{enableHighAccuracy:true,timeout:15000,maximumAge:0});
   timer=setInterval(()=>{if(!fix||Date.now()-fix.timestamp>20000)navigator.geolocation.getCurrentPosition(f=>{if(watch!==null){fix=f;send()}},e=>message.textContent=gpsError(e),{timeout:9000})},10000);
  });
  button(tools,'Stop sharing',stop);
 }
 async function refresh(){
  try{
   const [fix,pickup,dest]=await data();
   out.textContent=fix?(simulated?'SIMULATED · ':'GPS · ')+fix.slice(0,2).map(n=>n.toFixed(5)).join(', ')+' · '+new Date(fix[2]).toLocaleTimeString():'Waiting for a fresh GPS reading.';
   const points=[['Pickup',pickup],['Destination',dest],['Courier',fix]];
   if(!fix){
    if(origin){origin=null;routeTime=0;draw(points,null)}
    draw(points);
    if(pickup[0]==null||dest[0]==null||!await online){eta.textContent='Street routing unavailable.';return;}
    if(Date.now()-routeTime>180000){
     routeTime=Date.now();
     try{
      const route=(await geo.get('route',{p:pickup,to:dest}))[0];
      if(!origin){
       draw(points,route);
       eta.textContent='Pickup to destination · '+(route.properties.distance/1000).toFixed(1)+' km · '+Math.ceil(route.properties.time/60)+' min · ETA excludes live traffic';
      }
     }catch{eta.textContent='Street routing unavailable.'}
    }
    return;
   }
   draw(points);
   if(!await online||dest[0]==null){eta.textContent='Route unavailable. A saved destination and enabled map provider are required.';return;}
   if(Date.now()-routeTime<60000&&origin&&Math.hypot(origin[0]-fix[0],origin[1]-fix[1])<.001)return;
   if(origin&&Date.now()-routeTime<15000)return;
   routeTime=Date.now();origin=fix;
   try{
    const route=(await geo.get('route',{p:fix.slice(0,2),to:dest}))[0];
    draw(points,route);
    eta.textContent=(route.properties.distance/1000).toFixed(1)+' km · '+Math.ceil(route.properties.time/60)+' min · ETA excludes live traffic';
   }catch{eta.textContent='Route temporarily unavailable.'}
  }catch(e){out.textContent=e.message;draw([],null);eta.textContent='';if(watch!==null)stop()}
 }
 refresh();const poll=setInterval(refresh,10000);
 try{
  ws=new WebSocket(base.replace(/^http/,'ws')+'updates');
  ws.onopen=()=>ws.send(id+':'+script.dataset.token);ws.onmessage=refresh;ws.onclose=()=>{ws=null};
 }catch{}
 addEventListener('pagehide',()=>{stop();clearInterval(poll);ws?.close()});
 addEventListener('pageshow',e=>{if(e.persisted)location.reload()});
}
document.querySelectorAll('[data-pin],[data-ride]').forEach(setup);

