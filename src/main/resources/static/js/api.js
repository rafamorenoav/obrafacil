/**
 * Comunicación con la API REST del servidor.
 * Todas las funciones devuelven una promesa; si la respuesta no es correcta
 * lanzan un ApiError con el mensaje del servidor y los errores por campo.
 */

export class ApiError extends Error {
    constructor(message, status, fieldErrors = {}) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

async function request(url, { method = "GET", body } = {}) {
    let response;
    try {
        response = await fetch(url, {
            method,
            headers: body ? { "Content-Type": "application/json" } : {},
            body: body ? JSON.stringify(body) : undefined,
        });
    } catch {
        throw new ApiError("No se puede conectar con el servidor. ¿Está arrancada la aplicación?", 0);
    }

    if (response.status === 204) return null;

    const data = await response.json().catch(() => null);
    if (!response.ok) {
        throw new ApiError(data?.message || `Error ${response.status}`, response.status, data?.fieldErrors);
    }
    return data;
}

/** Crea (POST) o actualiza (PUT) según haya id. */
function save(base, id, body) {
    return id
        ? request(`${base}/${id}`, { method: "PUT", body })
        : request(base, { method: "POST", body });
}

export const clientsApi = {
    list: () => request("/api/clients"),
    save: (id, client) => save("/api/clients", id, client),
    remove: (id) => request(`/api/clients/${id}`, { method: "DELETE" }),
};

export const worksApi = {
    list: () => request("/api/works"),
    save: (id, work) => save("/api/works", id, work),
    remove: (id) => request(`/api/works/${id}`, { method: "DELETE" }),
};
