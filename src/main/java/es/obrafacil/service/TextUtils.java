package es.obrafacil.service;

/** Utilidades para limpiar el texto que llega desde los formularios. */
final class TextUtils {

    private TextUtils() {
    }

    /** Quita espacios sobrantes y convierte las cadenas vacías en null. */
    static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
