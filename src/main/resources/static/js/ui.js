/** Utilidades de interfaz reutilizables: escapado, formato, avisos, confirmación y formularios. */

export const $ = (selector, root = document) => root.querySelector(selector);

/** Escapa texto para insertarlo de forma segura en HTML (evita XSS). */
export function esc(value) {
    return String(value ?? "").replace(/[&<>"']/g, (c) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
    })[c]);
}

export const STATUS_LABELS = {
    PENDIENTE: "Pendiente",
    EN_CURSO: "En curso",
    FINALIZADA: "Finalizada",
};

/** Convierte "2026-12-01" en "01/12/2026". */
export function formatDate(isoDate) {
    if (!isoDate) return "—";
    const [y, m, d] = isoDate.split("-");
    return `${d}/${m}/${y}`;
}

/** Muestra un aviso temporal en la esquina inferior. */
export function toast(message, type = "success") {
    const el = document.createElement("div");
    el.className = `toast${type === "error" ? " toast--error" : ""}`;
    el.textContent = message;
    $("#toasts").append(el);
    setTimeout(() => {
        el.classList.add("is-leaving");
        el.addEventListener("animationend", () => el.remove(), { once: true });
        setTimeout(() => el.remove(), 400); // por si las animaciones están desactivadas
    }, type === "error" ? 5000 : 3000);
}

/** Pide confirmación con un diálogo propio. Devuelve una promesa con true/false. */
export function confirmDialog(title, text) {
    const dialog = $("#confirm-dialog");
    $("#confirm-title").textContent = title;
    $("#confirm-text").textContent = text;
    dialog.returnValue = "";
    dialog.showModal();
    return new Promise((resolve) => {
        dialog.addEventListener("close", () => resolve(dialog.returnValue === "ok"), { once: true });
    });
}

/** Lee los campos de un formulario como objeto, quitando espacios sobrantes. */
export function readForm(form) {
    const data = {};
    for (const [key, value] of new FormData(form)) {
        data[key] = typeof value === "string" ? value.trim() : value;
    }
    return data;
}

/** Rellena un formulario a partir de un objeto (las claves coinciden con los "name"). */
export function fillForm(form, data) {
    for (const element of form.elements) {
        if (element.name && element.name in data) element.value = data[element.name] ?? "";
    }
}

/** Muestra los errores por campo debajo de cada input. */
export function showFieldErrors(form, errors = {}) {
    clearFieldErrors(form);
    for (const [field, message] of Object.entries(errors)) {
        const slot = form.querySelector(`[data-error-for="${field}"]`);
        if (!slot) continue;
        slot.textContent = message;
        slot.closest(".field")?.classList.add("has-error");
    }
    form.querySelector(".has-error input, .has-error select, .has-error textarea")?.focus();
}

export function clearFieldErrors(form) {
    form.querySelectorAll("[data-error-for]").forEach((slot) => (slot.textContent = ""));
    form.querySelectorAll(".has-error").forEach((field) => field.classList.remove("has-error"));
}

/**
 * Validación en el navegador antes de enviar (campos obligatorios y formato),
 * con los mismos mensajes que devuelve el servidor.
 */
export function validateForm(form, messages) {
    const errors = {};
    for (const element of form.elements) {
        if (!element.name || element.validity.valid) continue;
        errors[element.name] = element.validity.valueMissing
            ? messages[element.name]?.required ?? "Este campo es obligatorio."
            : messages[element.name]?.invalid ?? "El valor no es válido.";
    }
    showFieldErrors(form, errors);
    return Object.keys(errors).length === 0;
}
