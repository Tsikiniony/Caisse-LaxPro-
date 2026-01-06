const API_P = "/api/produits";
const API_C = "/api/produits/categories";
const API_S = "/api/stock";

const tableBody = document.getElementById("ptable-body");
const form = document.getElementById("create-produit");
const nomEl = document.getElementById("p_nom");
const prixEl = document.getElementById("p_prix");
const catEl = document.getElementById("p_cat");
const qInitEl = document.getElementById("p_qinit");

async function fetchJSON(url, options) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `Erreur ${res.status}`);
  }
  return res.status !== 204 ? res.json() : null;
}

function rowTemplate(p) {
  const tr = document.createElement('tr');
  tr.dataset.id = p.id;
  tr.innerHTML = `
    <td style="padding:8px; min-width:180px"><input class="p_nom" type="text" value="${p.nom || ''}" /></td>
    <td style="padding:8px; min-width:160px"><select class="p_cat"></select></td>
    <td style="padding:8px; min-width:120px"><input class="p_prix" type="number" min="0" step="0.01" value="${p.prix}" /></td>
    <td style="padding:8px; min-width:140px"><input class="s_init" type="number" min="0" step="1" placeholder="Init" /></td>
    <td style="padding:8px; min-width:140px"><input class="s_dispo" type="number" min="0" step="1" readonly placeholder="Dispo" /></td>
    <td style="padding:8px">
      <span class="spinner"></span>
      <button class="secondary save" type="button">Enregistrer</button>
      <button class="danger delete" type="button">Supprimer</button>
    </td>
  `;

  const sCat = tr.querySelector('.p_cat');
  const nomI = tr.querySelector('.p_nom');
  const prixI = tr.querySelector('.p_prix');
  const saveBtn = tr.querySelector('.save');
  const delBtn = tr.querySelector('.delete');
  const sInit = tr.querySelector('.s_init');
  const sDispo = tr.querySelector('.s_dispo');

  fillCategories(sCat, p.categorie?.id).catch(console.error);

  async function refreshStock() {
    try {
      const st = await fetchJSON(`${API_S}/${p.id}`);
      if (!st) { sDispo.value = ''; sInit.value = ''; return; }
      sDispo.value = st.quantiteDisponible;
      sInit.value = st.quantiteInitiale;
    } catch { sDispo.value = ''; sInit.value = ''; }
  }
  refreshStock();

  const spinner = tr.querySelector('.spinner');

  function showToast(msg) {
    const root = document.getElementById('toast-root');
    if (!root) return;
    const el = document.createElement('div');
    el.className = 'toast';
    el.textContent = msg;
    root.appendChild(el);
    // trigger transition
    requestAnimationFrame(() => el.classList.add('show'));
    setTimeout(() => {
      el.classList.remove('show');
      setTimeout(() => el.remove(), 200);
    }, 2000);
  }

  saveBtn.addEventListener('click', async () => {
    const id = p.id;
    const payload = {
      nom: nomI.value.trim(),
      prix: parseFloat(prixI.value),
      categorieId: parseInt(sCat.value, 10)
    };
    spinner.classList.add('show');
    const updated = await fetchJSON(`${API_P}/${id}`, { method: 'PUT', body: JSON.stringify(payload)});
    nomI.value = updated.nom;
    prixI.value = updated.prix;
    sCat.value = updated.categorie?.id;

    // Si init saisi, mettre à jour le stock initial
    const q = sInit.value !== '' ? parseInt(sInit.value, 10) : null;
    if (q !== null && !Number.isNaN(q) && q >= 0) {
      await fetchJSON(`${API_S}/${id}/init`, { method: 'POST', body: JSON.stringify({ quantiteInitiale: q })});
      sInit.value = '';
      await refreshStock();
    }
    spinner.classList.remove('show');
    showToast('Produit enregistré');
  });

  delBtn.addEventListener('click', async () => {
    spinner.classList.add('show');
    await fetchJSON(`${API_P}/${p.id}`, { method: 'DELETE' });
    spinner.classList.remove('show');
    tr.remove();
    showToast('Produit supprimé');
  });

  return tr;
}

async function fillCategories(selectEl, selectedId) {
  const cats = await fetchJSON(API_C);
  selectEl.innerHTML = '';
  cats.forEach(c => {
    const opt = document.createElement('option');
    opt.value = c.id;
    opt.textContent = c.nom;
    if (selectedId && selectedId === c.id) opt.selected = true;
    selectEl.appendChild(opt);
  });
}

async function load() {
  await fillCategories(catEl);
  const produits = await fetchJSON(API_P);
  tableBody.innerHTML = '';
  produits.forEach(p => tableBody.appendChild(rowTemplate(p)));
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const payload = {
    nom: nomEl.value.trim(),
    prix: parseFloat(prixEl.value),
    categorieId: parseInt(catEl.value, 10),
    quantiteInitiale: qInitEl && qInitEl.value !== '' ? parseInt(qInitEl.value, 10) : null
  };
  const created = await fetchJSON(API_P, { method: 'POST', body: JSON.stringify(payload)});
  tableBody.prepend(rowTemplate(created));
  form.reset();
  await fillCategories(catEl);
});

load().catch(console.error);
