(()=>{
 const boxes=[...document.querySelectorAll('[data-step]')];
 if(!boxes.length)return;
 const url=base+'customer/cart/state';
 const cart=!!document.querySelector('[data-line]');
 const money=x=>'₹'+(x/100).toFixed(2);
 const badge=document.querySelector('nav a[href$="/customer/cart"]');
 const info=document.createElement('p');
 info.setAttribute('role','status');info.className='cart-status';
 document.querySelector('main').prepend(info);
 const bar=document.createElement('aside');
 bar.className='cart-dock';
 bar.hidden=true;
 bar.innerHTML='<span role="status" aria-live="polite"></span><a>View cart →</a>';
 bar.querySelector('a').href=base+'customer/cart';
 if(!cart)document.body.append(bar);
 let pending=Promise.resolve();
 function render(rows){
  let count=0,total=0;
  for(const [,qty,price] of rows){count+=qty;total+=qty*Math.round(price*100)}
  if(badge)badge.innerHTML='Cart'+(count?'<span class="pill">'+count+'</span>':'');
  info.textContent='';
  bar.hidden=cart||!count;
  document.body.classList.toggle('has-cart-dock',!bar.hidden);
  bar.firstChild.textContent=count+(count===1?' item added':' items added')+' · '+money(total);
  for(const box of boxes){
   const row=rows.find(r=>r[0]===Number(box.dataset.step)), form=box.closest('form');
   if(cart&&!row){form.closest('tr').remove();continue}
   if(!box.isConnected)continue;
   const input=form.querySelector('input[name=quantity]'),primary=form.querySelector('button[type=submit]');
   if(!cart){
    form.classList.add('order-control');
    primary.textContent='ADD';
    primary.setAttribute('aria-label','Add '+(form.closest('.item')?.querySelector('h3')||document.querySelector('h1')).textContent.trim()+' to cart');
   }
   input.hidden=true;primary.hidden=!!row;primary.style.display=row?'none':'inline-flex';
   box.replaceChildren();box.hidden=!row;
   if(!row)continue;
   const [,qty,price]=row, line=money(qty*Math.round(price*100));
   input.value=cart?qty:1;
   if(cart)form.closest('tr').querySelector('[data-line]').textContent=line;
   box.innerHTML='<span class="counter"><button type="button" aria-label="Decrease quantity">−</button><output>'+qty+'</output><button type="button" aria-label="Increase quantity">+</button></span>'+(cart?'':' <strong>'+line+'</strong>');
   const [minus,plus]=box.querySelectorAll('button');
   if(qty===1)minus.remove();
   else minus.onclick=()=>change(box,-1);
   plus.onclick=()=>change(box,1);
  }
  if(cart){
   const subtotal=document.querySelector('p.total');
   if(subtotal)subtotal.textContent='Subtotal: '+money(total);
   if(!count){
    const table=document.querySelector('.tablewrap');
    if(table){table.nextElementSibling.remove();table.innerHTML='<p class="card">Your cart is empty. <a href="'+base+'home#restaurants">Browse restaurants</a></p>'}
   }
  }
 }
 function change(box,delta){
  pending=pending.then(async()=>{
   if(delta<0 && Number(box.querySelector('output')?.value||0)<=1)return;
   const body=new URLSearchParams({foodItemId:box.dataset.step,delta,csrfToken:script.dataset.token});
   const r=await fetch(url,{method:'POST',body});
   if(r.status===409){location.href=base+'customer/cart?conflict='+box.dataset.step+'&qty=1';return}
   if(!r.ok||r.redirected)throw Error();
   render(await r.json());
  }).catch(()=>{info.textContent='Cart update failed. Check availability or sign in again.'});
 }
 async function sync(){
  try{
   const r=await fetch(url,{cache:'no-store'});if(!r.ok||r.redirected)throw Error();
   const rows=await r.json();
   for(const box of boxes){
    const f=box.closest('form');
    f.onsubmit=e=>{e.preventDefault();if(!cart)change(box,1)};
    if(cart){
     const remove=f.closest('tr').querySelector('form[action$="/remove"]');
     remove.onsubmit=e=>{
      e.preventDefault();
      pending=pending.then(async()=>{
       const r=await fetch(remove.action,{method:'POST',body:new URLSearchParams(new FormData(remove))});
       if(!r.ok)throw Error();
       await sync();
      }).catch(()=>{info.textContent='Unable to remove item.'});
     };
    }
   }
   render(rows);
  }catch{info.textContent='Live updates unavailable. Use the regular form or reload.'}
 }
 document.addEventListener('visibilitychange',()=>{
  if(!document.hidden)pending=pending.then(sync);
 });
 sync();addEventListener('pageshow',e=>{if(e.persisted)location.reload()});
})();