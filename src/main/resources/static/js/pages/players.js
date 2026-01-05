(async function(){
  const tbody = document.getElementById('playersTbody');
  const search = document.getElementById('playerSearch');
  const divisionSelect = document.getElementById('divisionFilter');

  const base = window.APP_BASE || '';

  function escapeHtml(s){
    return (s||'').toString().replace(/[&<>'\"]/g, c => ({
      '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;'
    }[c]||c));
  }

  let data = [];
  let divisionsById = {}; // id -> name

  function divisionLabel(divisionId){
    if(divisionId === null || divisionId === undefined || divisionId === '') return '';
    const k = String(divisionId);
    return divisionsById[k] || k;
  }

  function row(p){
    const img = p.imageUrl || (base + '/uploads/defaults/player.jpg');
    const divLabel = divisionLabel(p.divisionId);
    return `
      <tr>
        <td><img src="${img}" alt="" class="fa-avatar" style="width:42px;height:42px;border-radius:12px;object-fit:cover;border:1px solid rgba(255,255,255,.12)"/></td>
        <td>
          <div class="fw-semibold">${escapeHtml(p.nom)}</div>
          <div class="text-muted small">${escapeHtml(p.email || '')}</div>
        </td>
        <td>${escapeHtml(p.position || '')}</td>
        <td>${p.age ?? ''}</td>
        <td>${escapeHtml(divLabel)}</td>
        <td class="text-end">
          <a class="btn btn-sm btn-outline-light" href="${base}/admin/view/players/${p.id}/edit" title="Edit"><i class="fa-solid fa-pen"></i></a>
        </td>
      </tr>`;
  }

  async function loadDivisions(){
    if(!divisionSelect) return;
    try{
      const res = await FA.apiFetch('/api/academy/divisions');
      if(!res.ok) return;
      const divs = await res.json();
      divisionsById = {};
      const opts = ['<option value="">All Divisions</option>'];
      (divs || []).forEach(d => {
        if(d && d.id != null){
          divisionsById[String(d.id)] = d.nom || d.name || ('Division #' + d.id);
          opts.push(`<option value="${d.id}">${escapeHtml(divisionsById[String(d.id)])}</option>`);
        }
      });
      // If you want "Unassigned" filter
      opts.push('<option value="__unassigned__">Unassigned</option>');
      divisionSelect.innerHTML = opts.join('');
    }catch(_){ /* ignore */ }
  }

  async function loadPlayers(){
    tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted py-4">Loading…</td></tr>`;
    const res = await FA.apiFetch('/api/players');
    if(!res.ok){
      tbody.innerHTML = `<tr><td colspan="6" class="text-center text-danger py-4">Failed to load players</td></tr>`;
      return;
    }
    data = await res.json();
  }

  function render(){
    const q = (search?.value || '').toLowerCase();
    const divVal = divisionSelect?.value || '';

    let filtered = data;
    if(divVal === '__unassigned__'){
      filtered = filtered.filter(p => p.divisionId == null);
    }else if(divVal){
      filtered = filtered.filter(p => String(p.divisionId) === String(divVal));
    }
    if(q){
      filtered = filtered.filter(p => (p.nom||'').toLowerCase().includes(q) || (p.email||'').toLowerCase().includes(q));
    }
    tbody.innerHTML = filtered.length
      ? filtered.map(row).join('')
      : `<tr><td colspan="6" class="text-center text-muted py-4">No players found</td></tr>`;
  }

  if(search){ search.addEventListener('input', render); }
  if(divisionSelect){ divisionSelect.addEventListener('change', render); }

  await loadDivisions();
  await loadPlayers();
  render();
})();





