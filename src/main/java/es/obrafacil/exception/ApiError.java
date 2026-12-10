package es.obrafacil.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato común de todas las respuestas de error de la API.
 *
 * @param fieldErrors errores de validación por campo (vacío si no aplica)
 */
public record ApiError(LocalDateTime timestamp, int status, String message,
                       Map<String, String> fieldErrors) {

    public static ApiError of(int status, String message) {
        return new ApiError(LocalDateTime.now(), status, message, Map.of());
    }

    public static ApiError of(int status, String message, Map<String, String> fieldErrors) {
        return new ApiError(LocalDateTime.now(), status, message, fieldErrors);
    }
}
