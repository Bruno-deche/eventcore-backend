package it.epicode.eventcore.exceptions;

/**
 * Eccezione lanciata quando una risorsa richiesta
 * non viene trovata nel sistema.
 *
 * Viene intercettata dal GlobalExceptionHandler
 * e mappata su HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Costruttore con messaggio di errore.
     *
     * @param message descrizione della risorsa non trovata
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
