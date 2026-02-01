package it.epicode.eventcore.exceptions;

import java.time.LocalDateTime;

/**
 * DTO standard per rappresentare un errore REST in modo consistente.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /**
     * Costruttore completo.
     *
     * @param timestamp timestamp dell'errore
     * @param status    status HTTP
     * @param error     descrizione breve dello status
     * @param message   messaggio dettagliato
     * @param path      endpoint richiesto
     */
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }
}
