function renderTable() {
  if (!lastData) return;
  tableBody.innerHTML = '';
  const nameQ = (fltName?.value || '').trim().toLowerCase();
  const catQ = fltCat?.value || '';
  (lastData.statsProduits || [])
    .filter(p => !nameQ || (p.nomProduit || '').toLowerCase().includes(nameQ))
    .filter(p => !catQ || (p.categorieNom || '') === catQ)
    .forEach(p => {
      const tr = document.createElement('tr');
      const diff = (p.ventesRealisees || 0) - (p.valeurStockInitial || 0);
      tr.innerHTML = `
        <td>${p.nomProduit || ''}</td>
        <td>${p.categorieNom || ''}</td>
        <td>${fmt(p.valeurStockInitial)}</td>
        <td>${fmt(p.ventesRealisees)}</td>
        <td class="${diff >= 0 ? 'positive' : 'negative'}">${fmt(diff)}</td>
      `;
      tableBody.appendChild(tr);
    });
}

fltName?.addEventListener('input', renderTable);
fltCat?.addEventListener('change', renderTable);
const API_STATS = "/api/stats/sales";

const totalCaEl = document.getElementById('total-ca');
const totalStockValueEl = document.getElementById('total-stock-value');
const totalDiffEl = document.getElementById('total-diff');
const tableBody = document.getElementById('stats-table-body');
const fltName = document.getElementById('flt-name');
const fltCat = document.getElementById('flt-cat');
let lastData = null;

const fmt = (n) => new Intl.NumberFormat('fr-MG', { style: 'currency', currency: 'MGA', minimumFractionDigits: 0, maximumFractionDigits: 0 }).format(Number(n) || 0);

async function fetchJSON(url, options) {
  const res = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
}

async function loadStats() {
  try {
    const data = await fetchJSON(API_STATS);

    // Populate summary cards
    if (totalCaEl) totalCaEl.textContent = fmt(data.totalGlobalVentes);
    if (totalStockValueEl) totalStockValueEl.textContent = fmt(data.totalGlobalStockInitialValue);
    if (totalDiffEl) {
      const diff = data.totalGlobalVentes - data.totalGlobalStockInitialValue;
      totalDiffEl.textContent = fmt(diff);
      totalDiffEl.classList.toggle('positive', diff >= 0);
      totalDiffEl.classList.toggle('negative', diff < 0);
    }

    lastData = data;
    // Populate category filter (unique list)
    const cats = Array.from(new Set((data.statsProduits || []).map(p => p.categorieNom).filter(Boolean)));
    // Reset and fill only once or when list changes
    if (fltCat && fltCat.options.length <= 1) {
      cats.sort().forEach(c => {
        const opt = document.createElement('option');
        opt.value = c;
        opt.textContent = c;
        fltCat.appendChild(opt);
      });
    }
    renderTable();

  } catch (e) {
    console.error("Erreur de chargement des stats:", e);
    if (tableBody) tableBody.innerHTML = `<tr><td colspan="4" style="color:var(--danger)">Erreur de chargement des données. Le backend est-il prêt ?</td></tr>`;
  }
}

loadStats().catch(console.error);
