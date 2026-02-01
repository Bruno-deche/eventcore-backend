package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.BookingRequest;
import it.epicode.eventcore.dto.responses.BookingResponse;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.services.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Controller REST per la gestione delle Booking.
 *
 * <p>Nota security "da esame":
 * - GET /bookings -> tipicamente ADMIN-only (configurato in SecurityConfig)
 * - GET /bookings/{id} -> OWNER o ADMIN (check nel service)
 * - GET /bookings/me -> booking dell'utente loggato
 * - POST /bookings -> crea booking per utente loggato (JWT)
 * - PATCH /bookings/{id}/confirm -> OWNER o ADMIN (check nel service)
 * - PATCH /bookings/{id}/cancel -> OWNER o ADMIN (check nel service)
 * - DELETE /bookings/{id} -> OWNER o ADMIN (check nel service)
 */
@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    /**
     * Costruttore con dependency injection.
     *
     * @param bookingService service booking
     */
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * GET /bookings
     * Recupera tutte le booking.
     *
     * <p>Tipicamente ADMIN-only via SecurityConfig.</p>
     *
     * @return lista booking
     */
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAll() {
        return ResponseEntity.ok(bookingService.getAll());
    }

    /**
     * GET /bookings/{id}
     * Recupera una booking per id.
     *
     * <p>Regola: solo OWNER o ADMIN. Il controllo viene applicato nel service.</p>
     *
     * @param id id booking
     * @return booking
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getByIdSecure(id));
    }

    /**
     * GET /bookings/me
     * Recupera le booking dell'utente autenticato.
     *
     * <p>Usa Principal per ottenere l'email dal token JWT (principal.getName()).</p>
     *
     * @param principal utente autenticato
     * @return lista booking dell'utente loggato
     */
    @GetMapping("/me")
    public ResponseEntity<List<BookingResponse>> getMine(Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new BadRequestException("Principal non valido: autenticazione mancante");
        }
        return ResponseEntity.ok(bookingService.getByUserEmail(principal.getName()));
    }

    /**
     * POST /bookings
     * Crea una nuova booking per l'utente autenticato.
     *
     * <p>
     * Regola: la booking viene sempre associata al principal (JWT),
     * quindi il client non può impersonare altri utenti.
     * </p>
     *
     * @param request payload validato
     * @param principal utente autenticato
     * @return booking creata
     */
    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingRequest request, Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new BadRequestException("Principal non valido: autenticazione mancante");
        }
        BookingResponse created = bookingService.create(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PATCH /bookings/{id}/confirm
     * Conferma una booking (solo se PENDING).
     *
     * <p>Regola: OWNER o ADMIN (check nel service).</p>
     *
     * @param id id booking
     * @return booking aggiornata
     */
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirm(id));
    }

    /**
     * PATCH /bookings/{id}/cancel
     * Cancella una booking e ripristina le quantità.
     *
     * <p>Regola: OWNER o ADMIN (check nel service).</p>
     *
     * @param id id booking
     * @return 204 No Content
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        bookingService.cancel(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /bookings/{id}
     * Elimina una booking.
     *
     * <p>Regola: solo OWNER o ADMIN (check nel service).</p>
     *
     * @param id id booking
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}



