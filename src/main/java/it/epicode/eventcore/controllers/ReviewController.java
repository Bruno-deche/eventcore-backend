package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.ReviewRequest;
import it.epicode.eventcore.dto.requests.ReviewUpdateRequest;
import it.epicode.eventcore.dto.responses.ReviewResponse;
import it.epicode.eventcore.services.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST per la gestione delle Review.
 *
 * <p>Nota security "da esame":
 * - GET /reviews, /reviews/{id}, /reviews/event/{eventId}: pubblici (lettura)
 * - POST /reviews: autenticato (creazione review)
 * - PUT/DELETE /reviews/{id}: OWNER o ADMIN (check nel service)
 * - GET /reviews/me: autenticato (review dell'utente loggato)
 * </p>
 */
@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * Costruttore con dependency injection.
     *
     * @param reviewService service review
     */
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * GET /reviews
     * Recupera tutte le review.
     *
     * @return lista review
     */
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getAll() {
        return ResponseEntity.ok(reviewService.getAll());
    }

    /**
     * GET /reviews/{id}
     * Recupera una review per id.
     *
     * @param id id review
     * @return review
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getById(id));
    }

    /**
     * GET /reviews/event/{eventId}
     * Recupera tutte le review di un evento.
     *
     * @param eventId id evento
     * @return lista review dell'evento
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<ReviewResponse>> getByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(reviewService.getByEventId(eventId));
    }

    /**
     * GET /reviews/me
     * Recupera tutte le review dell'utente autenticato.
     *
     * @return lista review dell'utente loggato
     */
    @GetMapping("/me")
    public ResponseEntity<List<ReviewResponse>> getMyReviews() {
        return ResponseEntity.ok(reviewService.getMyReviews());
    }

    /**
     * POST /reviews
     * Crea una review.
     *
     * <p>Nota: user NON arriva dal client (preso dal JWT nel service).
     *
     * @param request payload validato
     * @return review creata
     */
    @PostMapping
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request) {
        ReviewResponse created = reviewService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /reviews/{id}
     * Aggiorna rating/comment di una review.
     *
     * <p>Nota: solo OWNER o ADMIN (controllo nel service).
     *
     * @param id id review
     * @param request payload update validato
     * @return review aggiornata
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> update(@PathVariable Long id, @Valid @RequestBody ReviewUpdateRequest request) {
        return ResponseEntity.ok(reviewService.update(id, request));
    }

    /**
     * DELETE /reviews/{id}
     * Elimina una review.
     *
     * <p>Nota: solo OWNER o ADMIN (controllo nel service).
     *
     * @param id id review
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}




