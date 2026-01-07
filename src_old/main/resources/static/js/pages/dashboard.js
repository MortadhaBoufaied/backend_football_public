(async function(){
  try{
    const r1 = await FA.apiFetch('/api/players');
    if(r1.ok){
      const players = await r1.json();
      const el = document.getElementById('kpiPlayers');
      if(el) el.textContent = players.length;
    }
    const r2 = await FA.apiFetch('/api/admin/users');
    if(r2.ok){
      const users = await r2.json();
      const trainers = users.filter(u => (u.mainRole||'').toUpperCase()==='TRAINER' || (u.roles||[]).some(r => (r.name||'').toUpperCase()==='TRAINER'));
      const el = document.getElementById('kpiCoaches');
      if(el) el.textContent = trainers.length;
    }
  }catch(e){}
})();






