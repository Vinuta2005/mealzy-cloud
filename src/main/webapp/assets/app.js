'use strict';
const script=document.currentScript;
const base=new URL('../',script.src).href, assets=base+'assets/';
const $=s=>document.querySelector(s);
const reduced=matchMedia('(prefers-reduced-motion: reduce)').matches;
function loadFile(file){
 return new Promise((ok,fail)=>{
  const s=document.createElement('script');s.src=assets+file;s.onload=ok;s.onerror=fail;document.head.append(s);
 });
}
if($('.dishes')){
 const move=dir=>{
  const shelf=$('.dishes'), max=shelf.scrollWidth-shelf.clientWidth;
  shelf.scrollTo({left:dir>0&&shelf.scrollLeft>=max-2?0:dir<0&&shelf.scrollLeft<2?max:shelf.scrollLeft+dir*shelf.clientWidth*.65,behavior:reduced?'instant':'smooth'});
 };
 $('#prev').onclick=()=>move(-1);$('#next').onclick=()=>move(1);
}
document.querySelectorAll('[data-food]').forEach(box=>{
 const n=box.dataset.food.toLowerCase();
 const photo=Object.entries({'pizza':'pizza','burger':'burger','biryani':'biryani','dosa':'south-indian','lassi':'beverages','jamun':'desserts'}).find(([k])=>n.includes(k));
 if(photo){const img=new Image();img.src=assets+photo[1]+'.jpg';img.alt='Illustrative photograph of '+n;box.append(img);}
 else box.textContent='🍽';
});
document.querySelectorAll('input[type=tel]').forEach(input=>{
 input.placeholder='10-digit Indian number';
 input.autocomplete='tel-national';
 const hint=document.createElement('small');
 hint.className='india-hint';
 hint.textContent='India (+91) · 10 digits';
 if(input.value.startsWith('+91') && input.value.length===13)input.value=input.value.slice(3);
 if(input.value && !/^[1-9][0-9]{9}$/.test(input.value)){
   input.value='';
   hint.textContent='Enter an Indian number to replace the previous international number.';
 }
 input.after(hint);
 input.addEventListener('input',()=>{
   input.value=input.value.replace(/[ ()-]/g,'').replace(/^[+]91(?=[0-9]{10}$)/,'');
 });
});
async function models(){
 await loadFile('three.min.js');await loadFile('GLTFLoader.js');
 document.querySelectorAll('[data-model]').forEach(el=>{
  const observer=new IntersectionObserver(entries=>{
   el.visible=entries[0].isIntersecting;
   if(!el.visible||el.started)return;
   el.started=true;
   new THREE.GLTFLoader().load(assets+el.dataset.model+'.glb',g=>{
    const obj=g.scene,scene=new THREE.Scene(),group=new THREE.Group();
    const bb=new THREE.Box3().setFromObject(obj);
    obj.position.sub(bb.getCenter(new THREE.Vector3()));
    group.add(obj);scene.add(group);
    const camera=new THREE.PerspectiveCamera(35,1,.001,1000);
    const radius=bb.getBoundingSphere(new THREE.Sphere()).radius;
    group.scale.setScalar(1/radius);camera.position.set(0,1.45,3.2);camera.lookAt(0,0,0);
    // Project the real GLB mesh vertices, cull back faces and shade triangles on the CPU.
    const canvas=document.createElement('canvas'),ctx=canvas.getContext('2d');
    const meshes=[];
    obj.traverse(m=>{if(m.isMesh)meshes.push(m)});
    el.append(canvas);
    canvas.tabIndex=0;canvas.setAttribute('aria-label','Rotate '+el.dataset.model+' with arrow keys');
    let drag=null,dirty=true;
    canvas.onkeydown=e=>{
     if(['ArrowRight','ArrowLeft'].includes(e.key)){
      e.preventDefault();group.rotation.y+=e.key==='ArrowRight'?.25:-.25;dirty=true;
     }
    };
    canvas.onpointerdown=e=>{drag=e.clientX;canvas.setPointerCapture(e.pointerId)};
    canvas.onpointermove=e=>{if(drag!==null){group.rotation.y+=(e.clientX-drag)*.018;drag=e.clientX;dirty=true}};
    canvas.onpointercancel=canvas.onpointerup=()=>drag=null;
    new ResizeObserver(()=>{
     const w=el.clientWidth,h=el.clientHeight;if(!h)return;
     camera.aspect=w/h;camera.updateProjectionMatrix();camera.updateMatrixWorld();
     const scale=Math.min(devicePixelRatio,2);canvas.width=w*scale;canvas.height=h*scale;dirty=true;
    }).observe(el);
    function paint(){
     const w=canvas.width/2,h=canvas.height/2,faces=[];
     scene.updateMatrixWorld(true);
     for(const mesh of meshes){
      const g=mesh.geometry,idx=g.index.array,v=[];
      const matrix=new THREE.Matrix4().multiplyMatrices(camera.matrixWorldInverse,mesh.matrixWorld);
      for(let i=0;i<g.attributes.position.count;i++)
       v.push(new THREE.Vector3().fromBufferAttribute(g.attributes.position,i).applyMatrix4(matrix));
      const color=mesh.material.color;
      for(let i=0;i<idx.length;i+=3){
       const a=v[idx[i]],b=v[idx[i+1]],c=v[idx[i+2]];
       const n=new THREE.Vector3().subVectors(b,a).cross(new THREE.Vector3().subVectors(c,a)).normalize();
       if(n.dot(a)>=0)continue;
       const brightness=.59+.45*Math.max(0,n.y*.7+n.z*.58-n.x*.4);
       const rgb=[color.r,color.g,color.b].map(x=>Math.round(255*Math.pow(x,.55)*brightness));
       faces.push({a,b,c,z:a.z+b.z+c.z,fill:'rgb('+rgb.join(',')+')'});
      }
      for(const p of v){p.applyMatrix4(camera.projectionMatrix);p.x=w*(1+p.x);p.y=h*(1-p.y)}
     }
     ctx.clearRect(0,0,w*2,h*2);ctx.lineWidth=.75;
     for(const {a,b,c,fill} of faces.sort((f,g)=>f.z-g.z)){
      ctx.fillStyle=ctx.strokeStyle=fill;ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.lineTo(c.x,c.y);ctx.closePath();ctx.fill();ctx.stroke();
     }
    }
    let last=0;
    function draw(t){
     requestAnimationFrame(draw);
     if(!el.visible||document.hidden||t-last<45)return;
     if(drag===null&&!reduced){group.rotation.y+=Math.min(t-last,65)*.00042;dirty=true}
     if(dirty){paint();dirty=false}last=t;
    }
    requestAnimationFrame(draw);
   });
  });observer.observe(el);
 });
}
if($('[data-model]'))models().catch(()=>{});
if($('[data-ride],[data-pin]'))loadFile('tracking.js');

if(!reduced&&'IntersectionObserver' in window){
 const reveal=new IntersectionObserver(entries=>{
  for(const entry of entries)if(entry.isIntersecting){
   entry.target.animate([{opacity:.5,transform:'translateY(10px)'},{opacity:1,transform:'none'}],{duration:350,easing:'ease-out'});
   reveal.unobserve(entry.target);
  }
 });
 document.querySelectorAll('.restaurant,.partner-section,main .item').forEach(e=>reveal.observe(e));
}
document.querySelectorAll('header nav').forEach(nav=>{
 const toggle=document.createElement('button');
 toggle.className='menu-toggle';toggle.textContent='Menu +';
 toggle.setAttribute('aria-expanded','false');
 function set(open){
  nav.classList.toggle('expanded',open);toggle.setAttribute('aria-expanded',String(open));toggle.textContent=open?'Close ×':'Menu +';
 }
 toggle.onclick=()=>set(!nav.classList.contains('expanded'));
 nav.addEventListener('click',()=>set(false));nav.before(toggle);
});

// Each account field starts masked. Keep payment security codes masked.
document.querySelectorAll('input[type="password"][name]').forEach((field,i)=>{
 const wrap=document.createElement('span');
 wrap.className='password-box';
 field.before(wrap);
 const button=document.createElement('button');
 button.type='button';
 button.className='reveal-secret';
 if(!field.id) field.id='account-secret-'+i;
 button.setAttribute('aria-controls',field.id);
 const label=field.name.toLowerCase().includes('confirm')?'password confirmation':
   field.name==='oldPassword'?'current password':field.name==='newPassword'?'new password':'password';
 button.innerHTML='<svg width="23" height="23" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true"><path d="M2 12Q12 -3 22 12Q12 27 2 12Z"/><circle cx="12" cy="12" r="3"/><path class="slash" d="M3 3L21 21"/></svg>';
 function reveal(visible){
   field.type=visible?'text':'password';
   button.setAttribute('aria-label',(visible?'Hide ':'Show ')+label);
   button.title=button.getAttribute('aria-label');
   button.classList.toggle('showing',visible);
 }
 wrap.append(field,button);
 reveal(false);
 button.addEventListener('click',()=>reveal(field.type==='password'));
 field.form?.addEventListener('reset',()=>reveal(false));
 window.addEventListener('pagehide',()=>reveal(false));
});
