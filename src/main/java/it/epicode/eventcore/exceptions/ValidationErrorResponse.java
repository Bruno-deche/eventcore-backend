package it.epicode.eventcore.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO standard per errori di validazione (campi -> messaggi).
 */
public class ValidationErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;

    /**
     * Costruttore completo.
     *
     * @param timestamp        timestamp dell'errore
     * @param status           status HTTP
     * @param error            descrizione breve dello status
     * @param message          messaggio generale
     * @param path             endpoint richiesto
     * @param validationErrors mappa campo -> messaggio
     */
    public ValidationErrorResponse(
            LocalDateTime timestamp,
            int status,
            String error,
            String message,
            String path,
            Map<String, String> validationErrors
    ) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.validationErrors = validationErrors;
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

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }
}
