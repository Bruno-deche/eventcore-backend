package it.epicode.eventcore.exceptions;

/**
 * Eccezione usata quando una risorsa non viene trovata (HTTP 404).
 *
 * <p>Viene intercettata dal GlobalExceptionHandler per restituire
 * una risposta REST uniforme.</p>
 */
public class NotFoundException extends RuntimeException {

    /**
     * Costruttore con messaggio.
     *
     * @param message messaggio errore
     */
    public NotFoundException(String message) {
        super(message);
    }

    /**
     * Costruttore con messaggio + causa.
     *
     * @param message messaggio errore
     * @param cause causa originale
     */
    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
