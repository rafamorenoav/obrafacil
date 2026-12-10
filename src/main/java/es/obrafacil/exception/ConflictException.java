package es.obrafacil.exception;

/**
 * Se lanza cuando la operación choca con el estado actual de los datos (respuesta 409),
 * por ejemplo un email repetido o un cliente que todavía tiene obras.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
