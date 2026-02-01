package it.epicode.eventcore.exceptions;

/**
 * Eccezione custom per conflitti (HTTP 409), es: risorsa duplicata o vincolo violato.
 */
public class ConflictException extends RuntimeException {

    /**
     * Costruttore.
     *
     * @param message messaggio dell'errore
     */
    public ConflictException(String message) {
        super(message);
    }
}
