/**
 * ObraFácil · lógica de la interfaz.
 * Mantiene el estado (clientes, obras, filtros), pinta las tablas y
 * gestiona los formularios de alta/edición contra la API REST.
 */
import { ApiError, clientsApi, worksApi } from "./api.js";
import {
    $, esc, STATUS_LABELS, formatDate, toast, confirmDialog,
    readForm, fillForm, showFieldErrors, clearFieldErrors, validateForm,
} from "./ui.js";

const state = {
    clients: [],
    works: [],
    search: "",
    statusFilter: "",
    editingClientId: null,
    editingWorkId: null,
};

const clientForm = $("#client-form");
const workForm = $("#work-form");

const VALIDATION_MESSAGES = {
    name: { required: "El nombre es obligatorio." },
    email: { required: "El email es obligatorio.", invalid: "El email no tiene un formato válido." },
    title: { required: "El nombre de la obra es obligatorio." },
    clientId: { required: "Selecciona un cliente." },
};

const ICON_EDIT = '<svg aria-hidden="true"><use href="#i-edit"/></svg>';
const ICON_TRASH = '<svg aria-hidden="true"><use href="#i-trash"/></svg>';

/* ======================= Carga de datos ======================= */

async function loadData() {
    try {
        [state.clients, state.works] = await Promise.all([clientsApi.list(), worksApi.list()]);
        render();
    } catch (error) {
        toast(error.message, "error");
        renderEmpty("#clients-body", 4, "No se han podido cargar los clientes.");
        renderEmpty("#works-body", 5, "No se han podido cargar las obras.");
    }
}

/* ======================= Pintado ======================= */

function render() {
    renderStats();
    renderClientOptions();
    renderClients();
    renderWorks();
}

function renderStats() {
    $("#stat-clients").textContent = state.clients.length;
    for (const status of Object.keys(STATUS_LABELS)) {
        $(`#stat-${status}`).textContent = state.works.filter((w) => w.status === status).length;
    }
}

function renderClientOptions() {
    const select = $("#work-client");
    const selected = select.value;
    select.innerHTML = `<option value="">${state.clients.length ? "Selecciona un cliente" : "Primero crea un cliente"}</option>`
        + state.clients.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join("");
    select.value = selected;
}

function renderEmpty(tbodySelector, columns, text) {
    $(tbodySelector).innerHTML = `<tr><td class="empty" colspan="${columns}">${esc(text)}</td></tr>`;
}

function renderClients() {
    const query = state.search.toLowerCase();
    const visible = state.clients.filter((c) =>
        `${c.name} ${c.email}`.toLowerCase().includes(query));

    $("#clients-count").textContent = state.clients.length || "";

    if (visible.length === 0) {
        renderEmpty("#clients-body", 4, query
            ? "Ningún cliente coincide con la búsqueda."
            : "Todavía no hay clientes. Crea el primero con el formulario.");
        return;
    }

    $("#clients-body").innerHTML = visible.map((c) => `
        <tr class="${c.id === state.editingClientId ? "is-selected" : ""}">
            <td data-label="Nombre"><span class="cell-main">${esc(c.name)}</span></td>
            <td data-label="Contacto">${esc(c.email)}<span class="cell-sub">${esc(c.phone || "")}</span></td>
            <td data-label="Dirección">${esc(c.address || "—")}</td>
            <td class="col-actions">
                <button class="icon-btn" data-action="edit-client" data-id="${c.id}" title="Editar" aria-label="Editar ${esc(c.name)}">${ICON_EDIT}</button>
                <button class="icon-btn icon-btn--danger" data-action="delete-client" data-id="${c.id}" title="Eliminar" aria-label="Eliminar ${esc(c.name)}">${ICON_TRASH}</button>
            </td>
        </tr>`).join("");
}

function renderWorks() {
    const visible = state.works.filter((w) => !state.statusFilter || w.status === state.statusFilter);

    $("#works-count").textContent = state.works.length || "";

    if (visible.length === 0) {
        renderEmpty("#works-body", 5, state.statusFilter
            ? "No hay obras con este estado."
            : "Todavía no hay obras registradas.");
        return;
    }

    $("#works-body").innerHTML = visible.map((w) => `
        <tr class="${w.id === state.editingWorkId ? "is-selected" : ""}">
            <td data-label="Obra">
                <span class="cell-main">${esc(w.title)}</span>
                <span class="cell-sub">${esc(w.address || "")}</span>
            </td>
            <td data-label="Cliente">${esc(w.clientName)}</td>
            <td data-label="Inicio">${formatDate(w.startDate)}</td>
            <td data-label="Estado"><span class="badge badge--${w.status}">${STATUS_LABELS[w.status]}</span></td>
            <td class="col-actions">
                <button class="icon-btn" data-action="edit-work" data-id="${w.id}" title="Editar" aria-label="Editar ${esc(w.title)}">${ICON_EDIT}</button>
                <button class="icon-btn icon-btn--danger" data-action="delete-work" data-id="${w.id}" title="Eliminar" aria-label="Eliminar ${esc(w.title)}">${ICON_TRASH}</button>
            </td>
        </tr>`).join("");
}

/* ======================= Modo edición de formularios ======================= */

function setEditMode(form, { editing, title, tag }) {
    form.classList.toggle("is-editing", editing);
    $(tag).hidden = !editing;
    form.querySelector("h2").textContent = title;
    form.querySelector('[data-action="cancel"]').hidden = !editing;
}

function resetClientForm() {
    clientForm.reset();
    clearFieldErrors(clientForm);
    state.editingClientId = null;
    setEditMode(clientForm, { editing: false, title: "Nuevo cliente", tag: "#client-editing-tag" });
    renderClients();
}

function resetWorkForm() {
    workForm.reset();
    clearFieldErrors(workForm);
    state.editingWorkId = null;
    setEditMode(workForm, { editing: false, title: "Nueva obra", tag: "#work-editing-tag" });
    renderWorks();
}

function startEditClient(id) {
    const client = state.clients.find((c) => c.id === id);
    if (!client) return;
    resetClientForm();
    state.editingClientId = id;
    fillForm(clientForm, client);
    setEditMode(clientForm, { editing: true, title: "Editar cliente", tag: "#client-editing-tag" });
    renderClients();
    clientForm.scrollIntoView({ behavior: "smooth", block: "start" });
    $("#client-name").focus({ preventScroll: true });
}

function startEditWork(id) {
    const work = state.works.find((w) => w.id === id);
    if (!work) return;
    resetWorkForm();
    state.editingWorkId = id;
    fillForm(workForm, work);
    setEditMode(workForm, { editing: true, title: "Editar obra", tag: "#work-editing-tag" });
    renderWorks();
    workForm.scrollIntoView({ behavior: "smooth", block: "start" });
    $("#work-title").focus({ preventScroll: true });
}

/* ======================= Guardar ======================= */

/** Envía un formulario deshabilitando el botón mientras se guarda. */
async function submitForm(form, action) {
    if (!validateForm(form, VALIDATION_MESSAGES)) return;
    const button = form.querySelector('[type="submit"]');
    button.disabled = true;
    try {
        await action(readForm(form));
    } catch (error) {
        if (error instanceof ApiError && error.fieldErrors && Object.keys(error.fieldErrors).length) {
            showFieldErrors(form, error.fieldErrors);
        }
        toast(error.message, "error");
    } finally {
        button.disabled = false;
    }
}

clientForm.addEventListener("submit", (event) => {
    event.preventDefault();
    submitForm(clientForm, async ({ name, email, phone, address }) => {
        const isEdit = state.editingClientId !== null;
        await clientsApi.save(state.editingClientId, { name, email, phone, address });
        resetClientForm();
        await loadData();
        toast(isEdit ? "Cliente actualizado." : "Cliente creado.");
    });
});

workForm.addEventListener("submit", (event) => {
    event.preventDefault();
    submitForm(workForm, async ({ title, clientId, description, address, startDate, status }) => {
        const isEdit = state.editingWorkId !== null;
        await worksApi.save(state.editingWorkId, {
            title,
            clientId: Number(clientId),
            description,
            address,
            startDate: startDate || null,
            status,
        });
        resetWorkForm();
        await loadData();
        toast(isEdit ? "Obra actualizada." : "Obra creada.");
    });
});

/* ======================= Eliminar ======================= */

async function deleteClient(id) {
    const client = state.clients.find((c) => c.id === id);
    const ok = await confirmDialog("¿Eliminar cliente?",
        `Se eliminará «${client?.name}». Esta acción no se puede deshacer.`);
    if (!ok) return;
    try {
        await clientsApi.remove(id);
        if (state.editingClientId === id) resetClientForm();
        await loadData();
        toast("Cliente eliminado.");
    } catch (error) {
        toast(error.message, "error");
    }
}

async function deleteWork(id) {
    const work = state.works.find((w) => w.id === id);
    const ok = await confirmDialog("¿Eliminar obra?",
        `Se eliminará «${work?.title}». Esta acción no se puede deshacer.`);
    if (!ok) return;
    try {
        await worksApi.remove(id);
        if (state.editingWorkId === id) resetWorkForm();
        await loadData();
        toast("Obra eliminada.");
    } catch (error) {
        toast(error.message, "error");
    }
}

/* ======================= Eventos ======================= */

// Un único listener para todos los botones de las tablas (delegación de eventos)
document.addEventListener("click", (event) => {
    const button = event.target.closest("[data-action]");
    if (!button) return;
    const id = Number(button.dataset.id);
    switch (button.dataset.action) {
        case "edit-client": return startEditClient(id);
        case "delete-client": return deleteClient(id);
        case "edit-work": return startEditWork(id);
        case "delete-work": return deleteWork(id);
        case "cancel": return button.form === clientForm ? resetClientForm() : resetWorkForm();
    }
});

$("#client-search").addEventListener("input", (event) => {
    state.search = event.target.value.trim();
    renderClients();
});

$("#work-filter").addEventListener("click", (event) => {
    const chip = event.target.closest(".chip");
    if (!chip) return;
    state.statusFilter = chip.dataset.status;
    document.querySelectorAll("#work-filter .chip").forEach((c) => {
        const active = c === chip;
        c.classList.toggle("is-active", active);
        c.setAttribute("aria-pressed", active);
    });
    renderWorks();
});

// Al escribir en un campo con error, se quita el aviso de ese campo
for (const form of [clientForm, workForm]) {
    form.addEventListener("input", (event) => {
        const field = event.target.closest(".field");
        if (!field?.classList.contains("has-error")) return;
        field.classList.remove("has-error");
        field.querySelector("[data-error-for]").textContent = "";
    });
}

loadData();
