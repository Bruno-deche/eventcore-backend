package it.epicode.eventcore.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.epicode.eventcore.dto.requests.AuthLoginRequest;
import it.epicode.eventcore.dto.requests.AuthRegisterRequest;
import it.epicode.eventcore.dto.responses.AuthResponse;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller per autenticazione JWT (register e login).
 *
 * FIX Postman:
 * Se Postman invia Content-Type: text/plain, Spring non usa il converter JSON.
 * Quindi gestiamo anche text/plain parsando manualmente il JSON con ObjectMapper.
 */
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthController(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    // -------- REGISTER --------

    @PostMapping(
            value = "/register",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping(
            value = "/register",
            consumes = MediaType.TEXT_PLAIN_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AuthResponse> registerTextPlain(@RequestBody String body) {
        try {
            AuthRegisterRequest request = objectMapper.readValue(body, AuthRegisterRequest.class);
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
        } catch (Exception e) {
            throw new BadRequestException("Body non valido: invia un JSON valido (anche se Content-Type è text/plain).");
        }
    }

    // -------- LOGIN --------

    @PostMapping(
            value = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping(
            value = "/login",
            consumes = MediaType.TEXT_PLAIN_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AuthResponse> loginTextPlain(@RequestBody String body) {
        try {
            AuthLoginRequest request = objectMapper.readValue(body, AuthLoginRequest.class);
            return ResponseEntity.ok(authService.login(request));
        } catch (Exception e) {
            throw new BadRequestException("Body non valido: invia un JSON valido (anche se Content-Type è text/plain).");
        }
    }
}



