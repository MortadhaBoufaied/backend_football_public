(async function(){
  const form = document.querySelector('form[data-ajax="true"][data-load-url]');
  if(!form) return;
  const url=form.getAttribute('data-load-url');
  if(!url) return;
  try{
    const res=await fetch(url,{credentials:'same-origin'});
    if(!res.ok) return;
    const data=await res.json();
    const flat=FormHandler.flatten(data);
    FormHandler.setFormData(form, flat);
  }catch(e){ console.warn(e); }
})();




