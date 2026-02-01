package it.epicode.eventcore.dto.responses;

import java.time.LocalDateTime;

/**
 * DTO standard per la risposta di errore REST.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public ErrorResponse() {
    }

    /**
     * Costruttore completo.
     *
     * @param status  status HTTP
     * @param error   etichetta errore (es. Bad Request)
     * @param message messaggio leggibile
     * @param path    path della richiesta
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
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

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setPath(String path) {
        this.path = path;
    }
}



