/* =================== API =================== */
const API_PRODUCTS = "/api/produits/simple";
const API_ORDERS = "/api/commandes";
const API_STOCK = (id) => `/api/stock/${id}`;
const API_DETAILS = (id) => `/api/commandes/${id}/details`;
const API_ORDER = (id) => `/api/commandes/${id}`;

/* =================== DOM =================== */
const selectProd = document.getElementById('cmd_prod');
const inputQty = document.getElementById('cmd_qty');
const dispoEl = document.getElementById('cmd_dispo');
const paidInput = document.getElementById('cmd_paid');
const totalPreview = document.getElementById('cmd_total_preview');
const form = document.getElementById('cmd-form');

const addBtn = document.getElementById('cmd_add_line');
const cartBody = document.getElementById('cart-body');
const cartTotalEl = document.getElementById('cart-total');

const ordersTable = document.getElementById('cmd-new-table');
const sortSelect = document.getElementById('cmd-new-sort');
const searchInput = document.getElementById('cmd-new-search');

const modal = document.getElementById('cmd-new-modal');
const modalClose = document.getElementById('cmd-new-close');
const detailBody = document.getElementById('cmd-new-detail-body');

/* =================== DATA =================== */
let cart = [];
const productPrices = new Map();

/* =================== FORMAT =================== */
const fmtMoney = (n) =>
  new Intl.NumberFormat('fr-MG', {
    style: 'currency',
    currency: 'MGA',
    maximumFractionDigits: 0
  }).format(Number(n) || 0);

const fmtNumber = (n) =>
  new Intl.NumberFormat('fr-FR', {
    maximumFractionDigits: 0
  }).format(Number(n) || 0);

/* =================== UTIL =================== */
async function fetchJSON(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  if (!res.ok) throw new Error(await res.text());
  return res.status === 204 ? null : res.json();
}

function computeCartTotal() {
  return cart.reduce(
    (s, it) =>
      s + (productPrices.get(it.produitId) || 0) * it.quantite,
    0
  );
}

/* =================== PRODUITS =================== */
async function loadProducts() {
  const items = await fetchJSON(API_PRODUCTS);
  selectProd.innerHTML = '';
  productPrices.clear();

  items.forEach(p => {
    const opt = document.createElement('option');
    opt.value = p.id;
    opt.textContent = p.nom;
    selectProd.appendChild(opt);
    productPrices.set(p.id, Number(p.prix));
  });

  updateDispo();
  updateTotalPreview();
}

async function updateDispo() {
  const id = Number(selectProd.value);
  if (!id) return dispoEl.value = '';
  const st = await fetchJSON(API_STOCK(id));
  dispoEl.value = st?.quantiteDisponible ?? '';
}

function updateTotalPreview() {
  const id = Number(selectProd.value);
  const qty = Number(inputQty.value) || 0;
  const prix = productPrices.get(id) || 0;
  totalPreview.textContent = fmtMoney(prix * qty);
}

/* =================== PANIER =================== */
function renderCart() {
  cartBody.innerHTML = '';

  if (!cart.length) {
    cartBody.innerHTML = `
      <tr>
        <td colspan="5" style="text-align:center;color:#888">
          Aucun produit ajouté
        </td>
      </tr>`;
    cartTotalEl.textContent = fmtMoney(0);
    return;
  }

  let total = 0;

  cart.forEach((it, idx) => {
    const prix = productPrices.get(it.produitId) || 0;
    const line = prix * it.quantite;
    total += line;

    cartBody.innerHTML += `
      <tr>
        <td>${it.nom}</td>
        <td>${fmtMoney(prix)}</td>
        <td>${fmtNumber(it.quantite)}</td>
        <td>${fmtMoney(line)}</td>
        <td>
          <button type="button" class="danger" data-idx="${idx}">
            Retirer
          </button>
        </td>
      </tr>`;
  });

  cartTotalEl.textContent = fmtMoney(total);

  cartBody.querySelectorAll('.danger').forEach(btn => {
    btn.addEventListener('click', () => {
      cart.splice(Number(btn.dataset.idx), 1);
      renderCart();
    });
  });
}

/* =================== AJOUT PANIER =================== */
addBtn.addEventListener('click', () => {
  const pid = Number(selectProd.value);
  const qty = Number(inputQty.value);

  if (!pid || qty <= 0) {
    alert("Sélectionnez un produit et une quantité valide");
    return;
  }

  const dispo = Number(dispoEl.value);
  if (qty > dispo) {
    alert("Stock insuffisant");
    return;
  }

  const name = selectProd.options[selectProd.selectedIndex].textContent;

  const existing = cart.find(it => it.produitId === pid);
  if (existing) {
    existing.quantite += qty;
  } else {
    cart.push({ produitId: pid, quantite: qty, nom: name });
  }

  inputQty.value = '';
  updateTotalPreview();
  renderCart();
});

/* =================== SUBMIT COMMANDE =================== */
form.addEventListener('submit', async (e) => {
  e.preventDefault();

  if (!cart.length) {
    alert("Ajoutez au moins un produit");
    return;
  }

  const total = computeCartTotal();
  const paid = Number(paidInput.value) || 0;

  if (paid < total) {
    alert("Montant payé insuffisant");
    return;
  }

  const submitBtn = form.querySelector('button[type="submit"]');
  submitBtn.disabled = true;

  try {
    const created = await fetchJSON(API_ORDERS + "/bulk", {
      method: "POST",
      body: JSON.stringify({
        montantPaye: paid,
        items: cart.map(it => ({
          produitId: it.produitId,
          quantite: it.quantite
        }))
      })
    });

    cart = [];
    inputQty.value = '';
    paidInput.value = '';
    renderCart();

    await loadOrders();
    await openOrderModal(created.id);

  } catch (err) {
    alert("Erreur lors de l'envoi de la commande");
    console.error(err);
  } finally {
    submitBtn.disabled = false;
  }
});

/* =================== COMMANDES =================== */
async function loadOrders() {
  let rows = await fetchJSON(API_ORDERS);
  const pref = localStorage.getItem('cmd_new_sort') || 'desc';
  sortSelect.value = pref;

  const q = Number(searchInput.value);
  if (q) rows = rows.filter(r => r.id === q);

  rows.sort((a, b) =>
    pref === 'asc' ? a.id - b.id : b.id - a.id
  );

  ordersTable.innerHTML = rows.length
    ? ''
    : `<tr><td colspan="4">Aucune commande</td></tr>`;

  rows.forEach(c => {
    const valid = ['VALIDEE', 'VALIDÉE'].includes(c.statut?.toUpperCase());
    ordersTable.innerHTML += `
      <tr>
        <td>${c.id}</td>
        <td>${c.dateCommande?.replace('T',' ') || ''}</td>
        <td><span class="status ${valid ? 'status-validee' : 'status-attente'}">${c.statut}</span></td>
        <td><button class="secondary" data-id="${c.id}">Détails</button></td>
      </tr>`;
  });

  ordersTable.querySelectorAll('button.secondary').forEach(btn =>
    btn.addEventListener('click', () => openOrderModal(btn.dataset.id))
  );
}

/* =================== MODAL =================== */
async function openOrderModal(id) {
  const [rows, order] = await Promise.all([
    fetchJSON(API_DETAILS(id)),
    fetchJSON(API_ORDER(id))
  ]);

  detailBody.innerHTML = '';
  document.getElementById('cmd-new-meta-id').textContent = `#${id}`;

  let total = 0;

  rows.forEach(d => {
    const prix = Number(d.produit?.prix || 0);
    const qte = Number(d.quantite || 0);
    total += prix * qte;

    detailBody.innerHTML += `
      <tr>
        <td>${d.produit?.nom}</td>
        <td>${fmtMoney(prix)}</td>
        <td>${fmtNumber(qte)}</td>
        <td>${fmtMoney(prix * qte)}</td>
      </tr>`;
  });

  document.getElementById('cmd-new-total').textContent = fmtMoney(total);
  document.getElementById('cmd-new-paid').textContent = fmtMoney(order.montantPaye);
  document.getElementById('cmd-new-change').textContent =
    fmtMoney(order.montantPaye - total);

  modal.style.display = 'flex';
}

/* =================== EVENTS =================== */
selectProd.addEventListener('change', updateDispo);
selectProd.addEventListener('change', updateTotalPreview);
inputQty.addEventListener('input', updateTotalPreview);

modalClose.addEventListener('click', () => modal.style.display = 'none');
modal.addEventListener('click', e => e.target === modal && (modal.style.display = 'none'));

sortSelect.addEventListener('change', () => {
  localStorage.setItem('cmd_new_sort', sortSelect.value);
  loadOrders();
});

searchInput.addEventListener('input', loadOrders);

/* =================== INIT =================== */
Promise.all([loadProducts(), loadOrders()]);

/* =================== AUTO REFRESH STATUS =================== */
// Rafraîchit la liste toutes les 5 secondes
setInterval(() => {
  loadOrders();
}, 5000);
