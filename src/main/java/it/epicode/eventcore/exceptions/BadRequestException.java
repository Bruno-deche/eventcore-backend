package it.epicode.eventcore.exceptions;

/**
 * Eccezione per richieste non valide (HTTP 400).
 *
 * <p>Usata quando il client invia dati incoerenti o viola una business rule.</p>
 */
public class BadRequestException extends RuntimeException {

    /**
     * Costruttore con messaggio.
     *
     * @param message messaggio errore
     */
    public BadRequestException(String message) {
        super(message);
    }

    /**
     * Costruttore con messaggio + causa (utile per wrapping controllato).
     *
     * @param message messaggio errore
     * @param cause causa originale
     */
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}


