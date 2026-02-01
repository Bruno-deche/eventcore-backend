package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.BookingItemRequest;
import it.epicode.eventcore.dto.requests.BookingRequest;
import it.epicode.eventcore.dto.responses.BookingItemResponse;
import it.epicode.eventcore.dto.responses.BookingResponse;
import it.epicode.eventcore.entities.Booking;
import it.epicode.eventcore.entities.BookingItem;
import it.epicode.eventcore.entities.BookingStatus;
import it.epicode.eventcore.entities.Event;
import it.epicode.eventcore.entities.Role;
import it.epicode.eventcore.entities.TicketType;
import it.epicode.eventcore.entities.User;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.BookingRepository;
import it.epicode.eventcore.repositories.EventRepository;
import it.epicode.eventcore.repositories.TicketTypeRepository;
import it.epicode.eventcore.repositories.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service per la gestione delle Booking.
 *
 * <p>Contiene:
 * - logica di business (no overbooking, ticket appartenenti all'evento, stati booking)
 * - mapping Entity <-> DTO
 * - metodi READ con JOIN FETCH (repository) + @Transactional(readOnly=true) per evitare LazyInitializationException
 *
 * <p>Regole d'esame (security best practices):
 * - la creazione booking usa sempre l'utente autenticato (JWT) -> niente impersonation
 * - lettura per id / delete / conferma / cancel: solo OWNER o ADMIN
 * - lettura booking di un utente specifico (/users/{id}/bookings): solo ADMIN
 */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final AuthService authService;

    /**
     * Costruttore con dependency injection.
     *
     * @param bookingRepository repository booking
     * @param userRepository repository user
     * @param eventRepository repository event
     * @param ticketTypeRepository repository ticket type
     * @param authService service auth per utente autenticato (JWT)
     */
    public BookingService(BookingRepository bookingRepository,
                          UserRepository userRepository,
                          EventRepository eventRepository,
                          TicketTypeRepository ticketTypeRepository,
                          AuthService authService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.ticketTypeRepository = ticketTypeRepository;
        this.authService = authService;
    }

    /**
     * Recupera tutte le booking.
     *
     * <p>ADMIN-only a livello SecurityConfig.</p>
     *
     * @return lista booking in formato response
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getAll() {
        return bookingRepository.findAllWithItems().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recupera una booking per id (senza ownership check).
     *
     * <p>Preferisci {@link #getByIdSecure(Long)} per applicare regole d'esame (OWNER o ADMIN).</p>
     *
     * @param id id booking
     * @return booking in formato response
     */
    @Transactional(readOnly = true)
    public BookingResponse getById(Long id) {
        Booking booking = bookingRepository.findByIdWithItems(id)
                .orElseThrow(() -> new NotFoundException("Booking con id " + id + " non trovata"));
        return toResponse(booking);
    }

    /**
     * Recupera una booking per id con controllo security:
     * solo OWNER (utente della booking) o ADMIN.
     *
     * @param id id booking
     * @return booking in formato response
     */
    @Transactional(readOnly = true)
    public BookingResponse getByIdSecure(Long id) {
        Booking booking = bookingRepository.findByIdWithItems(id)
                .orElseThrow(() -> new NotFoundException("Booking con id " + id + " non trovata"));

        enforceOwnerOrAdmin(booking);

        return toResponse(booking);
    }

    /**
     * Recupera tutte le booking di un utente specifico.
     *
     * <p>
     * Regola d'esame consigliata: ADMIN-only.
     * Se vuoi esporre al singolo utente le proprie prenotazioni, usa {@link #getMyBookings()}.
     * </p>
     *
     * @param userId id utente
     * @return lista booking dell'utente
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getByUserId(Long userId) {

        // ✅ SECURITY: solo ADMIN può leggere le booking di un utente specifico
        enforceAdmin();

        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User con id " + userId + " non trovato"));

        return bookingRepository.findByUserIdWithItems(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recupera tutte le booking dell'utente autenticato tramite JWT.
     * Usato da: GET /users/me/bookings.
     *
     * @return lista booking dell'utente loggato
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings() {
        User user = authService.getAuthenticatedUser();

        return bookingRepository.findByUserIdWithItems(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Recupera tutte le booking di un utente tramite email (tipicamente usato per /bookings/me).
     *
     * @param email email dell'utente (di solito principal.getName())
     * @return lista booking dell'utente
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User con email " + email + " non trovato"));

        return bookingRepository.findByUserIdWithItems(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Crea una prenotazione usando l'utente autenticato (JWT).
     *
     * <p>Regole:
     * - richiesta con almeno un item
     * - ticket appartenenti all'evento
     * - quantità disponibili (NO overbooking)
     * - stato iniziale PENDING
     * - calcolo totale lato server
     * - decremento quantità lato server
     *
     * @param request booking request
     * @return booking creata in formato response
     */
    @Transactional
    public BookingResponse create(BookingRequest request) {
        User user = authService.getAuthenticatedUser();
        return createInternal(request, user);
    }

    /**
     * Crea una prenotazione usando l'email dell'utente autenticato (principal.getName()).
     *
     * <p>Questo è il metodo consigliato se il controller passa il principal.</p>
     *
     * @param request booking request
     * @param userEmail email utente autenticato
     * @return booking creata in formato response
     */
    @Transactional
    public BookingResponse create(BookingRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new NotFoundException("User con email " + userEmail + " non trovato"));
        return createInternal(request, user);
    }

    /**
     * Implementazione comune della create.
     *
     * @param request request
     * @param user utente già risolto (JWT o email)
     * @return response
     */
    private BookingResponse createInternal(BookingRequest request, User user) {

        if (request == null) {
            throw new BadRequestException("Payload booking mancante");
        }
        if (request.getEventId() == null) {
            throw new BadRequestException("eventId è obbligatorio");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("La prenotazione deve contenere almeno un item");
        }

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new NotFoundException("Event con id " + request.getEventId() + " non trovato"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);

        List<BookingItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (BookingItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getTicketTypeId() == null) {
                throw new BadRequestException("ticketTypeId è obbligatorio");
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new BadRequestException("La quantità deve essere maggiore di 0");
            }

            TicketType ticketType = ticketTypeRepository.findById(itemRequest.getTicketTypeId())
                    .orElseThrow(() -> new NotFoundException(
                            "TicketType con id " + itemRequest.getTicketTypeId() + " non trovato"));

            // Business rule: il ticket deve appartenere all'evento
            if (ticketType.getEvent() == null || ticketType.getEvent().getId() == null
                    || !ticketType.getEvent().getId().equals(event.getId())) {
                throw new BadRequestException("Il ticket selezionato non appartiene all'evento");
            }

            // Business rule: quantità disponibile (NO overbooking)
            if (ticketType.getQuantityAvailable() == null) {
                throw new BadRequestException("Quantità disponibile non presente per il ticket " + ticketType.getName());
            }
            if (itemRequest.getQuantity() > ticketType.getQuantityAvailable()) {
                throw new BadRequestException("Quantità non disponibile per il ticket " + ticketType.getName());
            }

            // Scala la disponibilità
            ticketType.setQuantityAvailable(
                    ticketType.getQuantityAvailable() - itemRequest.getQuantity()
            );

            BookingItem item = new BookingItem();
            item.setBooking(booking);
            item.setTicketType(ticketType);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(ticketType.getPrice());

            items.add(item);

            BigDecimal unitPrice = ticketType.getPrice() == null ? BigDecimal.ZERO : ticketType.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            total = total.add(lineTotal);
        }

        booking.setItems(items);
        booking.setTotalPrice(total);

        Booking saved = bookingRepository.save(booking);

        // Ricarico con JOIN FETCH per response consistente
        Booking reloaded = bookingRepository.findByIdWithItems(saved.getId())
                .orElseThrow(() -> new NotFoundException(
                        "Booking creata ma non recuperabile (id " + saved.getId() + ")"
                ));

        return toResponse(reloaded);
    }

    /**
     * Conferma una prenotazione.
     * Consentito solo se lo stato è PENDING e solo a OWNER o ADMIN.
     *
     * @param bookingId id booking
     * @return booking aggiornata in formato response
     */
    @Transactional
    public BookingResponse confirm(Long bookingId) {
        Booking booking = bookingRepository.findByIdWithItems(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking con id " + bookingId + " non trovata"));

        enforceOwnerOrAdmin(booking);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Solo una prenotazione PENDING può essere confermata");
        }

        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);

        Booking reloaded = bookingRepository.findByIdWithItems(saved.getId())
                .orElseThrow(() -> new NotFoundException(
                        "Booking aggiornata ma non recuperabile (id " + saved.getId() + ")"
                ));

        return toResponse(reloaded);
    }

    /**
     * Cancella una prenotazione e ripristina le quantità dei ticket.
     * Consentito solo a OWNER o ADMIN.
     *
     * @param bookingId id booking
     */
    @Transactional
    public void cancel(Long bookingId) {
        Booking booking = bookingRepository.findByIdWithItems(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking con id " + bookingId + " non trovata"));

        enforceOwnerOrAdmin(booking);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Prenotazione già cancellata");
        }

        // Ripristino quantità ticket
        if (booking.getItems() != null) {
            for (BookingItem item : booking.getItems()) {
                TicketType ticketType = item.getTicketType();
                if (ticketType != null && ticketType.getQuantityAvailable() != null) {
                    ticketType.setQuantityAvailable(
                            ticketType.getQuantityAvailable() + item.getQuantity()
                    );
                }
            }
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    /**
     * Elimina una booking (hard delete).
     * Consentito solo a OWNER o ADMIN.
     *
     * @param id id booking
     */
    @Transactional
    public void delete(Long id) {
        Booking existing = bookingRepository.findByIdWithItems(id)
                .orElseThrow(() -> new NotFoundException("Booking con id " + id + " non trovata"));

        enforceOwnerOrAdmin(existing);

        bookingRepository.delete(existing);
    }

    /**
     * Verifica che l'utente autenticato sia OWNER della booking oppure ADMIN.
     *
     * @param booking booking da controllare
     */
    private void enforceOwnerOrAdmin(Booking booking) {
        User current = authService.getAuthenticatedUser();

        boolean isAdmin = current.getRole() == Role.ADMIN;
        boolean isOwner = booking.getUser() != null
                && booking.getUser().getId() != null
                && booking.getUser().getId().equals(current.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Operazione non consentita: booking non appartenente all'utente");
        }
    }

    /**
     * Verifica che l'utente autenticato sia ADMIN.
     */
    private void enforceAdmin() {
        User current = authService.getAuthenticatedUser();
        if (current.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Operazione non consentita: richiesto ruolo ADMIN");
        }
    }

    /**
     * Mapper Entity -> BookingResponse.
     *
     * @param booking entity booking
     * @return response
     */
    private BookingResponse toResponse(Booking booking) {

        if (booking == null) {
            throw new NotFoundException("Booking non presente");
        }
        if (booking.getUser() == null || booking.getUser().getId() == null) {
            throw new BadRequestException("Dati booking non coerenti: user mancante");
        }
        if (booking.getEvent() == null || booking.getEvent().getId() == null) {
            throw new BadRequestException("Dati booking non coerenti: event mancante");
        }

        List<BookingItemResponse> itemResponses = booking.getItems() == null
                ? List.of()
                : booking.getItems().stream().map(this::toItemResponse).toList();

        return new BookingResponse(
                booking.getId(),
                booking.getBookingDate(),
                booking.getStatus() != null ? booking.getStatus().name() : null,
                booking.getTotalPrice(),
                booking.getUser().getId(),
                booking.getUser().getEmail(),
                booking.getEvent().getId(),
                booking.getEvent().getTitle(),
                itemResponses
        );
    }

    /**
     * Mapper Entity -> BookingItemResponse.
     *
     * @param item entity item
     * @return response item
     */
    private BookingItemResponse toItemResponse(BookingItem item) {

        if (item == null) {
            throw new BadRequestException("Item booking non valido");
        }
        if (item.getTicketType() == null || item.getTicketType().getId() == null) {
            throw new BadRequestException("Dati booking item non coerenti: ticketType mancante");
        }

        BigDecimal unitPrice = item.getUnitPrice() == null ? BigDecimal.ZERO : item.getUnitPrice();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        return new BookingItemResponse(
                item.getId(),
                item.getTicketType().getId(),
                item.getTicketType().getName(),
                item.getQuantity(),
                unitPrice,
                lineTotal
        );
    }
}








