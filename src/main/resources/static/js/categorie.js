const API = "/api/categories";

const listEl = document.getElementById("list");
const createForm = document.getElementById("create-form");
const nomInput = document.getElementById("nom");

async function fetchJSON(url, options) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) {
    const msg = await res.text();
    throw new Error(msg || `Erreur HTTP ${res.status}`);
  }
  return res.status !== 204 ? res.json() : null;
}

function itemTemplate(cat) {
  const div = document.createElement("div");
  div.className = "card item";
  div.dataset.id = cat.id;
  div.innerHTML = `
    <div class="name">
      <input class="edit-input" type="text" value="${cat.nom || ""}" />
    </div>
    <div class="actions">
      <button class="secondary save">Enregistrer</button>
      <button class="danger delete">Supprimer</button>
    </div>
  `;
  // actions
  const saveBtn = div.querySelector(".save");
  const delBtn = div.querySelector(".delete");
  const input = div.querySelector(".edit-input");

  saveBtn.addEventListener("click", async () => {
    const id = cat.id;
    const nom = input.value.trim();
    if (!nom) return;
    const updated = await fetchJSON(`${API}/${id}`, {
      method: "PUT",
      body: JSON.stringify({ nom }),
    });
    input.value = updated.nom;
  });

  delBtn.addEventListener("click", async () => {
    await fetchJSON(`${API}/${cat.id}`, { method: "DELETE" });
    div.remove();
  });

  return div;
}

async function load() {
  const data = await fetchJSON(API);
  listEl.innerHTML = "";
  data.forEach((c) => listEl.appendChild(itemTemplate(c)));
}

createForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const nom = nomInput.value.trim();
  if (!nom) return;
  const created = await fetchJSON(API, {
    method: "POST",
    body: JSON.stringify({ nom }),
  });
  listEl.prepend(itemTemplate(created));
  createForm.reset();
});

load();
