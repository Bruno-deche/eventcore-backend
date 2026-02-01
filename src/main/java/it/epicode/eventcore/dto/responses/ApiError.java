package it.epicode.eventcore.dto.responses;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO standard per risposte di errore (JSON) restituito dal GlobalExceptionHandler.
 *
 * <p>Campi:
 * - timestamp: quando è avvenuto l'errore
 * - status: codice HTTP (es. 400, 404, 403, 500)
 * - error: label breve (es. Bad Request)
 * - message: messaggio leggibile
 * - path: endpoint chiamato
 * - validationErrors: mappa campo -> messaggio (solo per errori di validazione)
 */
public class ApiError {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;

    /**
     * Costruttore vuoto.
     */
    public ApiError() {
    }

    /**
     * Costruttore base.
     *
     * @param timestamp timestamp
     * @param status status HTTP
     * @param error label errore
     * @param message messaggio
     * @param path path richiesta
     */
    public ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }
}
