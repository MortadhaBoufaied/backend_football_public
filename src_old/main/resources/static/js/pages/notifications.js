(async function(){
  const table=document.getElementById('notificationsTable');
  const tbody=table.querySelector('tbody');
  const search=document.getElementById('notificationSearch');
  function escapeHtml(s){
    return (s||'').toString().replace(/[&<>'\"]/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',''':'&#39;'}[c]||c));
  }
  let data=[];
  function render(){
    const q=(search?.value||'').toLowerCase();
    const filtered=!q?data:data.filter(x=>JSON.stringify(x).toLowerCase().includes(q));
    tbody.innerHTML = filtered.length ? filtered.map(item => `<tr><td>${escapeHtml(item.title||'')}</td><td>${escapeHtml(item.userId||'')}</td><td>${escapeHtml(item.createdAt||'')}</td><td>${item.read ? 'Yes':'No'}</td><td class="text-end"><a class="btn btn-sm btn-outline-light" href="#" data-action="mark-read" data-url="/api/notifications/${item.id}/read"><i class="fa-solid fa-check"></i></a><a class="btn btn-sm btn-outline-danger ms-1" href="#" data-action="delete" data-id="${item.id}" data-url="/api/notifications/${item.id}" data-item-name="${escapeHtml(item.title||'Notification')}"><i class="fa-solid fa-trash"></i></a></td></tr>`).join('') : `<tr><td colspan="100%" class="text-center text-muted py-4">No items found</td></tr>`;
    tbody.querySelectorAll('[data-action="delete"]').forEach(btn=>{
      btn.addEventListener('click', (e)=>{
        e.preventDefault();
        const url=btn.getAttribute('data-url');
        const name=btn.getAttribute('data-item-name')||'this item';
        AdminUtils.confirmAction(`Delete ${name}?`, async ()=>{
          try{
            await AdminUtils.apiCall(url, { method:'DELETE' });
            data = data.filter(d => String(d.id) !== String(btn.getAttribute('data-id')));
            render();
            AdminUtils.showSuccess('Deleted');
          }catch(err){ AdminUtils.showError(err.message||'Delete failed'); }
        });
      });
    });
    tbody.querySelectorAll('[data-action="mark-read"]').forEach(btn=>{
      btn.addEventListener('click', async (e)=>{
        e.preventDefault();
        const url=btn.getAttribute('data-url');
        try{
          await AdminUtils.apiCall(url, { method:'PUT' });
          await load();
          AdminUtils.showSuccess('Updated');
        }catch(err){ AdminUtils.showError(err.message||'Update failed'); }
      });
    });
  }
  async function load(){
    tbody.innerHTML=`<tr><td colspan="100%" class="text-center text-muted py-4">Loading…</td></tr>`;
    const res=await fetch('/api/notifications', { credentials:'same-origin' });
    if(!res.ok){ tbody.innerHTML=`<tr><td colspan="100%" class="text-center text-danger py-4">Failed to load</td></tr>`; return; }
    data=await res.json();
    render();
  }
  if(search) search.addEventListener('input', render);
  await load();
})();




