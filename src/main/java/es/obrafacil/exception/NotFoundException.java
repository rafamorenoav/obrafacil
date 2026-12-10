package es.obrafacil.exception;

/** Se lanza cuando no existe el recurso solicitado (respuesta 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
