package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.UpdateProfileImageRequest;
import it.epicode.eventcore.dto.requests.UserRequest;
import it.epicode.eventcore.dto.responses.BookingResponse;
import it.epicode.eventcore.dto.responses.UserResponse;
import it.epicode.eventcore.services.BookingService;
import it.epicode.eventcore.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller per la risorsa User.
 *
 * <p>
 * Nota security (best practice d'esame):
 * - gli endpoint /users/** (CRUD amministrativo) devono essere ADMIN-only (configurati in SecurityConfig)
 * - gli endpoint /users/me/** devono essere accessibili all'utente autenticato (profilo personale)
 * </p>
 *
 * Step 8:
 * - aggiunto endpoint per recuperare le booking di un utente
 * - separazione chiara delle responsabilità (UserService vs BookingService)
 * - utilizzo esclusivo di DTO in ingresso/uscita
 */
@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    /**
     * Costruttore con Dependency Injection.
     *
     * @param userService service che gestisce la logica di business sugli utenti
     * @param bookingService service che gestisce la logica di business delle booking
     */
    public UserController(UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.bookingService = bookingService;
    }

    /**
     * GET /users
     * Ritorna la lista di tutti gli utenti.
     *
     * <p>ADMIN-only (configurato in SecurityConfig).</p>
     *
     * @return lista di utenti in formato UserResponse
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * GET /users/{id}
     * Ritorna un utente tramite id.
     *
     * <p>ADMIN-only (configurato in SecurityConfig).</p>
     *
     * @param id id utente
     * @return utente in formato UserResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    /**
     * GET /users/me
     * Ritorna il profilo dell'utente autenticato.
     *
     * <p>
     * Utile per dimostrare il requisito d'esame: gestione profilo con email/dati personali
     * e possibilità di aggiornare la profile image dopo la registrazione.
     * </p>
     *
     * @return profilo utente in formato UserResponse
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    /**
     * GET /users/{id}/bookings
     * Ritorna tutte le prenotazioni associate a un utente.
     *
     * <p>
     * Best practice: tipicamente ADMIN-only (o owner-only). La regola viene applicata
     * via SecurityConfig / service (ownership check).
     * </p>
     *
     * @param id id utente
     * @return lista di booking dell'utente
     */
    @GetMapping("/{id}/bookings")
    public ResponseEntity<List<BookingResponse>> getUserBookings(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getByUserId(id));
    }

    /**
     * GET /users/me/bookings
     * Ritorna tutte le prenotazioni dell'utente autenticato.
     *
     * @return lista di booking dell'utente loggato
     */
    @GetMapping("/me/bookings")
    public ResponseEntity<List<BookingResponse>> getMyBookings() {
        return ResponseEntity.ok(bookingService.getMyBookings());
    }

    /**
     * PATCH /users/me/profile-image
     * Aggiorna l'immagine profilo dell'utente autenticato.
     *
     * @param request payload con profileImageUrl validato
     * @return utente aggiornato in formato UserResponse
     */
    @PatchMapping("/me/profile-image")
    public ResponseEntity<UserResponse> updateMyProfileImage(
            @Valid @RequestBody UpdateProfileImageRequest request
    ) {
        return ResponseEntity.ok(userService.updateMyProfileImage(request));
    }

    /**
     * POST /users
     * Crea un nuovo utente.
     *
     * <p>ADMIN-only (configurato in SecurityConfig).</p>
     *
     * @param request payload UserRequest validato
     * @return utente creato in formato UserResponse
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        UserResponse created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /users/{id}
     * Aggiorna un utente esistente.
     *
     * <p>ADMIN-only (configurato in SecurityConfig).</p>
     *
     * @param id id utente
     * @param request payload UserRequest validato
     * @return utente aggiornato in formato UserResponse
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request
    ) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    /**
     * DELETE /users/{id}
     * Elimina un utente.
     *
     * <p>ADMIN-only (configurato in SecurityConfig).</p>
     *
     * @param id id utente
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}







