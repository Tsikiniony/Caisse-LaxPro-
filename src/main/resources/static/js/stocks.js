const API_S = "/api/stocks";

const listEl = document.getElementById("slist");
const form = document.getElementById("create-stock");
const pIdEl = document.getElementById("s_produit");
const qInitEl = document.getElementById("s_qinit");
const qDispEl = document.getElementById("s_qdisp");

async function fetchJSON(url, options) {
  const res = await fetch(url, { headers: { "Content-Type": "application/json" }, ...options });
  if (!res.ok) throw new Error(await res.text());
  return res.status !== 204 ? res.json() : null;
}

function item(s) {
  const div = document.createElement('div');
  div.className = 'card item';
  div.dataset.id = s.id;
  div.innerHTML = `
    <div style="flex:1;display:grid;gap:6px">
      <div>Produit: ${s.produit?.id} - ${s.produit?.nom || ''}</div>
      <div style="display:flex;gap:8px">
        <input class="qinit" type="number" min="0" step="1" value="${s.quantiteInitiale}" />
        <input class="qdisp" type="number" min="0" step="1" value="${s.quantiteDisponible}" readonly/>
      </div>
    </div>
    <div class="actions">
      <button class="secondary save">Enregistrer</button>
      <button class="danger delete">Supprimer</button>
    </div>
  `;
  const saveBtn = div.querySelector('.save');
  const delBtn = div.querySelector('.delete');
  const qi = div.querySelector('.qinit');
  const qd = div.querySelector('.qdisp');

  saveBtn.addEventListener('click', async () => {
    const id = s.id;
    const body = { quantiteInitiale: parseInt(qi.value,10), quantiteDisponible: parseInt(qd.value,10) };
    const updated = await fetchJSON(`${API_S}/${id}`, { method: 'PUT', body: JSON.stringify(body) });
    qi.value = updated.quantiteInitiale;
    qd.value = updated.quantiteDisponible;
  });

  delBtn.addEventListener('click', async () => {
    await fetchJSON(`${API_S}/${s.id}`, { method: 'DELETE' });
    div.remove();
  });

  return div;
}

async function load() {
  const data = await fetchJSON(API_S);
  listEl.innerHTML = '';
  data.forEach(s => listEl.appendChild(item(s)));
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const body = {
    produitId: parseInt(pIdEl.value,10),
    quantiteInitiale: parseInt(qInitEl.value,10),
    quantiteDisponible: qDispEl.value ? parseInt(qDispEl.value,10) : null
  };
  const created = await fetchJSON(API_S, { method: 'POST', body: JSON.stringify(body) });
  listEl.prepend(item(created));
  form.reset();
});

load().catch(console.error);
