(()=>{
 const video=document.querySelector('.kitchen video');
 const reduced=matchMedia('(prefers-reduced-motion: reduce)');
 video.muted=true;
 function sync(){
   if(reduced.matches) video.pause();
   else video.play().catch(()=>{ /* Keep the poster if autoplay is blocked. */ });
 }
 reduced.addEventListener('change',sync);
 sync();
})();

(()=>{
 const header=document.querySelector('body>header');
 const update=()=>header.classList.toggle('scrolled',scrollY>24);
 update();
 addEventListener('scroll',update,{passive:true});
 header.addEventListener('click',e=>{
  if(e.target.closest('nav a') && header.querySelector('nav.expanded')) header.querySelector('.menu-toggle')?.click();
 });
})();
