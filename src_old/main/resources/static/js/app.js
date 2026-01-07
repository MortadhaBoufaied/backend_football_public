(function(){
  function apiBase(){
    return window.APP_BASE || (window.location.origin + (document.querySelector('meta[name="ctx"]')?.content || ''));
  }

  async function refreshCookie(){
    const res = await fetch(apiBase() + '/api/auth/refresh-cookie', {method:'POST', credentials:'include'});
    return res.ok;
  }

  async function apiFetch(path, opts){
    const url = path.startsWith('http') ? path : apiBase() + path;
    const options = Object.assign({credentials:'include'}, opts||{});

    let res = await fetch(url, options);

    if(res.status === 401){
      const ok = await refreshCookie();
      if(ok){
        res = await fetch(url, options);
      }
    }

    return res;
  }

  window.FA = { apiBase, apiFetch };
})();






