package it.epicode.eventcore.exceptions;

import it.epicode.eventcore.dto.responses.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestore globale delle eccezioni REST.
 *
 * <p>Obiettivi da consegna:
 * - Risposte consistenti in JSON (ApiError)
 * - 400 per payload/validazioni
 * - 401 per richieste non autorizzate
 * - 404 per risorse non trovate (inclusi endpoint inesistenti)
 * - 403 per accesso negato
 * - 409 per violazioni vincoli DB (es. email unique)
 * - 405 per metodo non supportato
 * - 500 per errori imprevisti (senza stacktrace al client)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gestione NotFound custom (HTTP 404).
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione ResourceNotFound custom (HTTP 404).
     * (es. usata da StripePaymentService o altri service)
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione endpoint non esistente (HTTP 404).
     *
     * Richiede:
     * spring.mvc.throw-exception-if-no-handler-found=true
     * spring.web.resources.add-mappings=false
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> handleNoHandlerFound(NoHandlerFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, "Endpoint non trovato", request.getRequestURI(), null);
    }

    /**
     * Gestione BadRequest custom (HTTP 400).
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione IllegalArgumentException (HTTP 400).
     * Utile per input non valido o risposte esterne non valide (meteo/geocoding).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione Unauthorized custom (HTTP 401).
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex, HttpServletRequest request) {
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione validazione DTO (@Valid) (HTTP 400).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }

        return buildError(HttpStatus.BAD_REQUEST, "Validazione fallita", request.getRequestURI(), fieldErrors);
    }

    /**
     * Gestione validazione su parametri (query/path) con @Validated (HTTP 400).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            String key = v.getPropertyPath() != null ? v.getPropertyPath().toString() : "param";
            errors.putIfAbsent(key, v.getMessage());
        }

        return buildError(HttpStatus.BAD_REQUEST, "Validazione fallita", request.getRequestURI(), errors);
    }

    /**
     * Gestione JSON malformato / parsing error (HTTP 400).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, "Payload non valido o JSON malformato", request.getRequestURI(), null);
    }

    /**
     * Gestione parametri non convertibili (HTTP 400).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String msg = "Parametro non valido: " + ex.getName();
        return buildError(HttpStatus.BAD_REQUEST, msg, request.getRequestURI(), null);
    }

    /**
     * Gestione parametri richiesti mancanti (HTTP 400).
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        String msg = "Parametro mancante: " + ex.getParameterName();
        return buildError(HttpStatus.BAD_REQUEST, msg, request.getRequestURI(), null);
    }

    /**
     * Gestione accesso negato (HTTP 403).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI(), null);
    }

    /**
     * Gestione metodo HTTP non supportato (HTTP 405).
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                             HttpServletRequest request) {
        return buildError(HttpStatus.METHOD_NOT_ALLOWED, "Metodo non consentito", request.getRequestURI(), null);
    }

    /**
     * Gestione vincoli DB (HTTP 409).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex,
                                                        HttpServletRequest request) {
        return buildError(HttpStatus.CONFLICT, "Violazione vincolo dati (es. valore duplicato)", request.getRequestURI(), null);
    }

    /**
     * Catch-all: errori non previsti (HTTP 500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Errore interno del server", request.getRequestURI(), null);
    }

    /**
     * Builder centralizzato ApiError.
     */
    private ResponseEntity<ApiError> buildError(HttpStatus status,
                                                String message,
                                                String path,
                                                Map<String, String> validationErrors) {

        ApiError body = new ApiError();
        body.setTimestamp(LocalDateTime.now());
        body.setStatus(status.value());
        body.setError(status.getReasonPhrase());
        body.setMessage(message);
        body.setPath(path);

        if (validationErrors != null && !validationErrors.isEmpty()) {
            body.setValidationErrors(validationErrors);
        }

        return ResponseEntity.status(status).body(body);
    }
}
















