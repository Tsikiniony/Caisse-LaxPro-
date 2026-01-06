const API_ORDERS = "/api/commandes";
const API_DETAILS = (id) => `/api/commandes/${id}/details`;

const table = document.getElementById('cmd-table');
const modal = document.getElementById('cmd-modal');
const modalClose = document.getElementById('cmd-close');
const detailBody = document.getElementById('cmd-detail-body');
const sortSelect = document.getElementById('cmd-sort');
const searchInput = document.getElementById('cmd-search');
// Channel for cross-page updates (auto-refresh across tabs)
const ordersChannel = (typeof BroadcastChannel !== 'undefined') ? new BroadcastChannel('orders') : null;

async function fetchJSON(url, options) {
  const res = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
  if (!res.ok) throw new Error(await res.text());
  return res.status !== 204 ? res.json() : null;
}

async function load() {
  let items = await fetchJSON(API_ORDERS);

  // Tri par ID (ordre de commande) + préférence mémorisée
  const pref = (localStorage.getItem('cmd_sort') || 'desc');
  if (sortSelect) sortSelect.value = pref;

  // Filtre dynamique par ID
  const q = searchInput && searchInput.value ? parseInt(searchInput.value, 10) : null;
  if (q && !Number.isNaN(q)) {
    items = (items || []).filter(x => (x.id ?? 0) === q);
  }

  // Appliquer le tri
  items = (items || []).slice().sort((a,b) => {
    const av = a.id ?? 0;
    const bv = b.id ?? 0;
    return pref === 'asc' ? (av - bv) : (bv - av);
  });

  table.innerHTML = '';
  items.forEach(c => {
    const tr = document.createElement('tr');
    const statusClass = c.statut?.toUpperCase() === 'VALIDEE' || c.statut?.toUpperCase() === 'VALIDÉE' ? 'status-validee' : 'status-attente';
    tr.innerHTML = `
      <td style="padding:8px">${c.id}</td>
      <td style="padding:8px">${c.dateCommande?.replace('T',' ') || ''}</td>
      <td style="padding:8px" class="cell-statut"><span class="status ${statusClass}">${c.statut}</span></td>
      <td style="padding:8px">
        <button class="secondary" data-id="${c.id}">Détails</button>
      </td>
    `;
    table.appendChild(tr);
  });

  // Ouvrir modal détails
  table.querySelectorAll('button.secondary').forEach(btn => {
    btn.addEventListener('click', async () => {
      const id = btn.getAttribute('data-id');
      const rows = await fetchJSON(API_DETAILS(id));
      detailBody.innerHTML = '';
      const metaId = document.getElementById('cmd-meta-id');
      if (metaId) metaId.textContent = `#${id}`;

      let total = 0;
      if (!rows || rows.length === 0) {
        const tr = document.createElement('tr');
        tr.innerHTML = `<td colspan="4" style="padding:8px; color:#555">Aucun détail</td>`;
        detailBody.appendChild(tr);
      } else {
        rows.forEach(d => {
          const prix = d.produit?.prix ?? 0;
          const qte = d.quantite ?? 0;
          const line = (Number(prix) || 0) * (Number(qte) || 0);
          total += line;
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td style="padding:6px">${d.produit?.nom || ''}</td>
            <td style="padding:6px">${prix}</td>
            <td style="padding:6px">${qte}</td>
            <td style="padding:6px">${line.toFixed(2)}</td>
          `;
          detailBody.appendChild(tr);
        });
      }
      const totalEl = document.getElementById('cmd-detail-total');
      if (totalEl) totalEl.textContent = total.toFixed(2);

      // Bouton Valider dans le modal
      const validateBtn = document.getElementById('cmd-validate-modal');
      if (validateBtn) {
        // Masquer si déjà validée
        const row = btn.closest('tr');
        const cellStatut = row?.querySelector('.cell-statut');
        const isValidated = (cellStatut?.textContent || '').toUpperCase() === 'VALIDEE' || (cellStatut?.textContent || '').toUpperCase() === 'VALIDÉE';
        validateBtn.style.display = isValidated ? 'none' : '';

        validateBtn.onclick = async () => {
          try {
            const res = await fetchJSON(`/api/commandes/${id}/valider`, { method: 'POST' });
            // Mettre à jour l'UI immédiatement
            if (cellStatut) {
              // Appliquer la classe de statut pour la couleur
              const statusClass = res.statut?.toUpperCase() === 'VALIDEE' || res.statut?.toUpperCase() === 'VALIDÉE' ? 'status-validee' : 'status-attente';
              cellStatut.innerHTML = `<span class="status ${statusClass}">${res.statut}</span>`;
            }
            validateBtn.style.display = 'none';

            // Fermer le modal
            modal.style.display = 'none';

            // Notifier les autres pages pour qu'elles se rafraîchissent aussi
            ordersChannel?.postMessage({ type: 'updated', source: 'validate', id });
          } catch (e) {
            console.error('Validation error', e);
            alert('Erreur lors de la validation');
          }
        };
      }

      modal.style.display = 'flex';
    });
  });
}

// Écouteurs du modal
modalClose?.addEventListener('click', () => { modal.style.display = 'none'; });
modal?.addEventListener('click', (e) => { if (e.target === modal) modal.style.display = 'none'; });

// Tri asc/desc
sortSelect?.addEventListener('change', () => {
  const v = sortSelect.value === 'asc' ? 'asc' : 'desc';
  localStorage.setItem('cmd_sort', v);
  load().catch(console.error);
});

// Recherche ID dynamique
searchInput?.addEventListener('input', () => {
  load().catch(console.error);
});

// BroadcastChannel: rafraîchit quand l’autre page publie un update
const BANNER_PREF_KEY = 'cmd_banner_enabled';
function bannerEnabled() {
  const v = localStorage.getItem(BANNER_PREF_KEY);
  return v === null ? true : v === '1';
}
function syncBannerToggleUI() {
  const toggle = document.getElementById('cmd-banner-toggle');
  if (toggle) toggle.checked = bannerEnabled();
}
function showBanner(msg) {
  if (!bannerEnabled()) return;
  const el = document.getElementById('cmd-banner');
  const text = document.getElementById('cmd-banner-text');
  if (!el || !text) return;
  text.textContent = msg;
  el.classList.add('show');
  clearTimeout(showBanner._t);
  showBanner._t = setTimeout(() => el.classList.remove('show'), 3000);
}

document.addEventListener('DOMContentLoaded', () => {
  syncBannerToggleUI();
  const closeBtn = document.getElementById('cmd-banner-close');
  if (closeBtn) closeBtn.addEventListener('click', () => {
    const el = document.getElementById('cmd-banner');
    if (el) el.classList.remove('show');
  });
  const toggle = document.getElementById('cmd-banner-toggle');
  if (toggle) toggle.addEventListener('change', (e) => {
    localStorage.setItem(BANNER_PREF_KEY, e.target.checked ? '1' : '0');
  });
});

if (ordersChannel) {
  ordersChannel.onmessage = (ev) => {
    if (ev?.data?.type === 'updated') {
      load().then(() => showBanner('Nouvelle commande reçue')).catch(console.error);
    }
  };
}

// Polling de secours plus rapide (1s) pour multi-appareils
setInterval(() => { load().then((_) => showBanner('Nouvelle commande reçue')).catch(() => {}); }, 1000);

// Chargement initial
load().catch(console.error);