
(function () {
    const tbody = document.getElementById('chatbotTbody');
    const searchBox = document.getElementById('searchBox');
    const refreshBtn = document.getElementById('refreshBtn');

    const esc = (s) => (s ?? '').toString().replace(/[&<>"']/g, (c) => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[c]);

    let cache = null;

    function render(rows) {
        const q = (searchBox?.value ?? '').toLowerCase().trim();
        const filtered = !q ? rows : rows.filter(r =>
            JSON.stringify(r).toLowerCase().includes(q)
        );

        if (!filtered.length) {
            tbody.innerHTML = `
        <tr><td colspan="100%" class="text-center text-muted py-4">No items found</td></tr>
      `;
            return;
        }

        tbody.innerHTML = filtered.map((item, idx) => {
            const fileUrl = item.fileUrl || item.filePath || null;
            const fileLink = fileUrl
                ? `${esc(fileUrl)}
             <i class="fa-solid fa-file-arrow-down"></i> Open file
           </a>
           <div class="small text-muted mt-1">${esc(item.filePath ?? '')}</div>`
                : `<span class="text-muted">No file</span>`;

            return `
        <tr data-id="${esc(item.id)}">
          <td>${idx + 1}</td>
          <td><div class="fw-semibold">${esc(item.question)}</div></td>
          <td><div class="text-truncate" style="max-width: 420px;">${esc(item.answer)}</div></td>
          <td><span class="badge bg-info text-dark">${esc(item.tags ?? '')}</span></td>
          <td>${fileLink}</td>
          <td class="text-end">
            /admin/chatbot-data/${esc(item.id)}/analyze
              <i class="fa-solid fa-magnifying-glass-chart"></i> Analyze
            </a>
            /admin/chatbot-data/${esc(item.id)}/delete
              <button type="submit" class="btn btn-outline-danger btn-sm ms-1">
                <i class="fa-solid fa-trash"></i> Delete
              </button>
            </form>
          </td>
        </tr>
      `;
        }).join('');
    }

    async function refresh() {
        try {
            const res = await fetch('/api/chatbot', { credentials: 'same-origin' });
            if (!res.ok) throw new Error('Failed to fetch chatbot data');
            cache = await res.json();
            render(cache);
        } catch (err) {
            console.error(err);
            // leave server-side DOM in place if refresh fails
        }
    }

    if (searchBox) searchBox.addEventListener('input', () => { if (cache) render(cache); });
    if (refreshBtn) refreshBtn.addEventListener('click', (e) => { e.preventDefault(); refresh(); });

    // optional: auto-refresh at page load
    // refresh();
})();
