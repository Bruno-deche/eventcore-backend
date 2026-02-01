package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.EventRequest;
import it.epicode.eventcore.dto.responses.DailyWeatherResponse;
import it.epicode.eventcore.dto.responses.EventBookingStatsResponse;
import it.epicode.eventcore.dto.responses.EventResponse;
import it.epicode.eventcore.entities.Category;
import it.epicode.eventcore.entities.Event;
import it.epicode.eventcore.entities.Location;
import it.epicode.eventcore.entities.Role;
import it.epicode.eventcore.entities.User;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.BookingRepository;
import it.epicode.eventcore.repositories.CategoryRepository;
import it.epicode.eventcore.repositories.EventRepository;
import it.epicode.eventcore.repositories.LocationRepository;
import it.epicode.eventcore.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service che gestisce la logica di business degli eventi.
 */
@Service
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final CategoryRepository categoryRepository;
    private final BookingRepository bookingRepository;
    private final WeatherService weatherService;

    /**
     * Costruttore con dependency injection.
     */
    public EventService(
            EventRepository eventRepository,
            UserRepository userRepository,
            LocationRepository locationRepository,
            CategoryRepository categoryRepository,
            BookingRepository bookingRepository,
            WeatherService weatherService
    ) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.categoryRepository = categoryRepository;
        this.bookingRepository = bookingRepository;
        this.weatherService = weatherService;
    }

    public EventResponse create(EventRequest request, String organizerEmail) {

        if (request == null) {
            throw new BadRequestException("Payload evento mancante");
        }

        User organizer = getUserByEmailOrThrow(organizerEmail);
        enforceOrganizerOrAdmin(organizer);
        validateEventDates(request.getStartDate(), request.getEndDate());

        Location location = getLocationOrThrow(request.getLocationId());
        Category category = getCategoryOrThrow(request.getCategoryId());

        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setOrganizer(organizer);
        event.setLocation(location);
        event.setCategory(category);

        if (event.getCreatedAt() == null) {
            event.setCreatedAt(LocalDateTime.now());
        }

        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }

    public EventResponse update(Long eventId, EventRequest request, String organizerEmail) {

        if (request == null) {
            throw new BadRequestException("Payload evento mancante");
        }

        User current = getUserByEmailOrThrow(organizerEmail);
        Event event = getEventOrThrow(eventId);

        enforceOwnerOrAdmin(event, current);
        validateEventDates(request.getStartDate(), request.getEndDate());

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartDate(request.getStartDate());
        event.setEndDate(request.getEndDate());
        event.setLocation(getLocationOrThrow(request.getLocationId()));
        event.setCategory(getCategoryOrThrow(request.getCategoryId()));

        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }

    public void delete(Long eventId, String organizerEmail) {
        User current = getUserByEmailOrThrow(organizerEmail);
        Event event = getEventOrThrow(eventId);

        enforceOwnerOrAdmin(event, current);
        eventRepository.delete(event);
    }

    @Transactional(readOnly = true)
    public EventResponse getById(Long eventId) {
        return toResponse(getEventOrThrow(eventId));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getAll() {
        return eventRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> searchEvents(
            String title,
            Long categoryId,
            String city,
            LocalDateTime startFrom,
            LocalDateTime startTo,
            Integer page,
            Integer size,
            String sortBy,
            String sortDir
    ) {
        int safePage = page == null || page < 0 ? 0 : page;

        int safeSize;
        if (size == null) safeSize = 10;
        else if (size < 1) safeSize = 1;
        else if (size > 50) safeSize = 50;
        else safeSize = size;

        String safeSortBy = (sortBy == null || sortBy.isBlank()) ? "startDate" : sortBy.trim();
        String safeSortDir = (sortDir == null || sortDir.isBlank()) ? "asc" : sortDir.trim().toLowerCase();

        Sort sort = "desc".equals(safeSortDir)
                ? Sort.by(safeSortBy).descending()
                : Sort.by(safeSortBy).ascending();

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        return eventRepository.searchEvents(title, categoryId, city, startFrom, startTo, pageable)
                .map(this::toResponse);
    }

    /**
     * Statistica "da esame":
     * numero di prenotazioni CONFIRMED per evento (ordinato desc).
     *
     * Endpoint: GET /events/stats/bookings
     *
     * @return lista statistiche
     */
    @Transactional(readOnly = true)
    public List<EventBookingStatsResponse> getConfirmedBookingsStatsByEvent() {
        return bookingRepository.getConfirmedBookingsStatsByEvent();
    }

    /**
     * Meteo giornaliero per un evento (usa lat/lon della Location).
     *
     * Endpoint: GET /events/{id}/weather/daily
     *
     * @param eventId id evento
     * @return lista DailyWeatherResponse
     */
    @Transactional(readOnly = true)
    public List<DailyWeatherResponse> getDailyWeatherByEventId(Long eventId) {

        Event event = getEventOrThrow(eventId);

        Location location = event.getLocation();
        if (location == null) {
            throw new BadRequestException("Location non presente per questo evento");
        }

        Double lat = location.getLatitude();
        Double lon = location.getLongitude();

        if (lat == null || lon == null) {
            throw new BadRequestException("Latitudine/Longitudine mancanti per la location. Esegui geocoding prima.");
        }

        // WeatherService lancia IllegalArgumentException -> sarà gestita dal Global Exception Handler
        return weatherService.getDailyForecast(lat, lon);
    }

    // -------------------------
    // Helpers (private)
    // -------------------------

    private void validateEventDates(LocalDateTime start, LocalDateTime end) {
        if (start == null) throw new BadRequestException("startDate è obbligatoria");
        if (end == null) throw new BadRequestException("endDate è obbligatoria");
        if (!start.isBefore(end)) throw new BadRequestException("La startDate deve essere precedente alla endDate");
    }

    private Event getEventOrThrow(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Evento non trovato con id: " + eventId));
    }

    private User getUserByEmailOrThrow(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email utente mancante nel token");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utente non trovato con email: " + email));
    }

    private Location getLocationOrThrow(Long locationId) {
        if (locationId == null) throw new BadRequestException("locationId è obbligatorio");
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new NotFoundException("Location non trovata con id: " + locationId));
    }

    private Category getCategoryOrThrow(Long categoryId) {
        if (categoryId == null) throw new BadRequestException("categoryId è obbligatorio");
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria non trovata con id: " + categoryId));
    }

    private void enforceOrganizerOrAdmin(User current) {
        if (current.getRole() != Role.ORGANIZER && current.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Operazione non consentita: richiesto ruolo ORGANIZER o ADMIN");
        }
    }

    private void enforceOwnerOrAdmin(Event event, User current) {
        boolean isAdmin = current.getRole() == Role.ADMIN;
        boolean isOwner = event.getOrganizer() != null
                && event.getOrganizer().getId() != null
                && event.getOrganizer().getId().equals(current.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Non sei autorizzato a modificare/eliminare questo evento");
        }
    }

    private EventResponse toResponse(Event event) {
        if (event == null) throw new NotFoundException("Evento non presente");

        EventResponse res = new EventResponse();
        res.setId(event.getId());
        res.setTitle(event.getTitle());
        res.setDescription(event.getDescription());
        res.setStartDate(event.getStartDate());
        res.setEndDate(event.getEndDate());
        res.setCreatedAt(event.getCreatedAt());

        if (event.getOrganizer() != null) {
            res.setOrganizerId(event.getOrganizer().getId());
        }

        if (event.getLocation() != null) {
            res.setLocationId(event.getLocation().getId());
            res.setLocationName(event.getLocation().getName());
            res.setLocationCity(event.getLocation().getCity());
        }

        if (event.getCategory() != null) {
            res.setCategoryId(event.getCategory().getId());
            res.setCategoryName(event.getCategory().getName());
        }

        return res;
    }
}
















