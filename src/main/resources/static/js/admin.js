
// Minimal admin helpers
(function(){
  // simple table filtering using a global search input
  const searchInput = document.querySelector('#globalSearch');
  if(searchInput){
    searchInput.addEventListener('input', () => {
      const q = searchInput.value.toLowerCase().trim();
      document.querySelectorAll('table[data-fa-search] tbody tr').forEach(tr => {
        const text = tr.innerText.toLowerCase();
        tr.style.display = (!q || text.includes(q)) ? '' : 'none';
      });
    });
  }
})();

// Helper to call DELETE endpoints from forms (since Spring MVC doesn't support _method by default)
async function faDelete(form){
  const url = form.getAttribute('action');
  try{
    const res = await fetch(url, {method:'DELETE', credentials:'include'});
    if(res.ok){ location.reload(); return; }
    const txt = await res.text();
    alert('Delete failed: ' + txt);
  }catch(e){
    alert('Delete failed: ' + e);
  }
}
