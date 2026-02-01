package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.ReviewRequest;
import it.epicode.eventcore.dto.requests.ReviewUpdateRequest;
import it.epicode.eventcore.dto.responses.ReviewResponse;
import it.epicode.eventcore.entities.BookingStatus;
import it.epicode.eventcore.entities.Event;
import it.epicode.eventcore.entities.Review;
import it.epicode.eventcore.entities.Role;
import it.epicode.eventcore.entities.User;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.BookingRepository;
import it.epicode.eventcore.repositories.EventRepository;
import it.epicode.eventcore.repositories.ReviewRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service per la gestione delle Review.
 *
 * <p>Regole d'esame (security + business):
 * - l'utente NON viene mai passato dal client: viene ricavato dal JWT (AuthService)
 * - una review può essere creata SOLO se l'utente ha almeno una booking CONFIRMED per quell'evento
 * - una sola review per user+event (evita duplicati)
 * - update/delete: solo OWNER o ADMIN
 * - mapping Entity <-> DTO
 */
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final AuthService authService;

    /**
     * Costruttore con dependency injection.
     *
     * @param reviewRepository repository review
     * @param eventRepository repository event
     * @param bookingRepository repository booking (per regola "review solo se prenotato")
     * @param authService service auth per utente autenticato (JWT)
     */
    public ReviewService(ReviewRepository reviewRepository,
                         EventRepository eventRepository,
                         BookingRepository bookingRepository,
                         AuthService authService) {
        this.reviewRepository = reviewRepository;
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.authService = authService;
    }

    /**
     * Recupera tutte le review.
     *
     * @return lista review
     */
    @Transactional(readOnly = true)
    public List<ReviewResponse> getAll() {
        return reviewRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recupera una review per id.
     *
     * @param id id review
     * @return review
     */
    @Transactional(readOnly = true)
    public ReviewResponse getById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review con id " + id + " non trovata"));
        return toResponse(review);
    }

    /**
     * Recupera tutte le review relative a un evento.
     *
     * @param eventId id evento
     * @return lista review dell'evento
     */
    @Transactional(readOnly = true)
    public List<ReviewResponse> getByEventId(Long eventId) {

        if (eventId == null) {
            throw new BadRequestException("eventId è obbligatorio");
        }

        eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event con id " + eventId + " non trovato"));

        return reviewRepository.findByEventId(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recupera tutte le review dell'utente autenticato.
     *
     * <p>Utile per endpoint tipo: GET /reviews/me</p>
     *
     * @return lista review dell'utente
     */
    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews() {
        User user = authService.getAuthenticatedUser();
        return reviewRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Crea una review.
     *
     * <p>Regole:
     * - user preso dal JWT
     * - event deve esistere
     * - l'utente deve avere almeno una booking CONFIRMED per l'evento
     * - una sola review per user+event
     *
     * @param request payload review
     * @return review creata
     */
    @Transactional
    public ReviewResponse create(ReviewRequest request) {

        if (request == null) {
            throw new BadRequestException("Payload review mancante");
        }
        if (request.getEventId() == null) {
            throw new BadRequestException("eventId è obbligatorio");
        }
        if (request.getRating() == null) {
            throw new BadRequestException("rating è obbligatorio");
        }

        User user = authService.getAuthenticatedUser();

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new NotFoundException("Event con id " + request.getEventId() + " non trovato"));

        boolean hasConfirmedBooking = bookingRepository.existsByUserIdAndEventIdAndStatus(
                user.getId(),
                event.getId(),
                BookingStatus.CONFIRMED
        );

        if (!hasConfirmedBooking) {
            throw new BadRequestException("Puoi lasciare una recensione solo dopo una prenotazione confermata per questo evento");
        }

        boolean alreadyReviewed = reviewRepository.existsByUserIdAndEventId(user.getId(), event.getId());
        if (alreadyReviewed) {
            throw new BadRequestException("Hai già lasciato una recensione per questo evento");
        }

        Review review = new Review();
        review.setUser(user);
        review.setEvent(event);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());

        Review saved = reviewRepository.save(review);
        return toResponse(saved);
    }

    /**
     * Aggiorna una review.
     *
     * <p>Regole:
     * - solo OWNER o ADMIN
     * - event e user NON si cambiano
     * - aggiorniamo solo i campi passati (rating/comment)
     *
     * @param id id review
     * @param request payload update
     * @return review aggiornata
     */
    @Transactional
    public ReviewResponse update(Long id, ReviewUpdateRequest request) {

        if (request == null) {
            throw new BadRequestException("Payload update review mancante");
        }

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review con id " + id + " non trovata"));

        enforceOwnerOrAdmin(review);

        if (request.getRating() != null) {
            review.setRating(request.getRating());
        }

        if (request.getComment() != null) {
            String trimmed = request.getComment().trim();
            if (!trimmed.isEmpty()) {
                review.setComment(trimmed);
            }
        }

        Review saved = reviewRepository.save(review);
        return toResponse(saved);
    }

    /**
     * Elimina una review.
     *
     * <p>Regola: solo OWNER o ADMIN.</p>
     *
     * @param id id review
     */
    @Transactional
    public void delete(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review con id " + id + " non trovata"));

        enforceOwnerOrAdmin(review);
        reviewRepository.delete(review);
    }

    /**
     * Verifica che l'utente autenticato sia OWNER della review oppure ADMIN.
     *
     * @param review review da controllare
     */
    private void enforceOwnerOrAdmin(Review review) {
        User current = authService.getAuthenticatedUser();

        boolean isAdmin = current.getRole() == Role.ADMIN;
        boolean isOwner = review.getUser() != null
                && review.getUser().getId() != null
                && review.getUser().getId().equals(current.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Operazione non consentita: review non appartenente all'utente");
        }
    }

    /**
     * Mapper Entity -> ReviewResponse.
     *
     * @param review entity
     * @return response
     */
    private ReviewResponse toResponse(Review review) {

        if (review == null) {
            throw new NotFoundException("Review non presente");
        }
        if (review.getUser() == null || review.getUser().getId() == null) {
            throw new BadRequestException("Dati review non coerenti: user mancante");
        }
        if (review.getEvent() == null || review.getEvent().getId() == null) {
            throw new BadRequestException("Dati review non coerenti: event mancante");
        }

        ReviewResponse res = new ReviewResponse();
        res.setId(review.getId());
        res.setRating(review.getRating());
        res.setComment(review.getComment());
        res.setCreatedAt(review.getCreatedAt());
        res.setUserId(review.getUser().getId());
        res.setUserEmail(review.getUser().getEmail());
        res.setEventId(review.getEvent().getId());
        res.setEventTitle(review.getEvent().getTitle());
        return res;
    }
}







