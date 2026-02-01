package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.EventRequest;
import it.epicode.eventcore.dto.responses.DailyWeatherResponse;
import it.epicode.eventcore.dto.responses.EventBookingStatsResponse;
import it.epicode.eventcore.dto.responses.EventResponse;
import it.epicode.eventcore.dto.responses.TicketTypeResponse;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.services.EventService;
import it.epicode.eventcore.services.TicketTypeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller REST per la gestione degli eventi.
 */
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final TicketTypeService ticketTypeService;

    public EventController(EventService eventService, TicketTypeService ticketTypeService) {
        this.eventService = eventService;
        this.ticketTypeService = ticketTypeService;
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getAll() {
        return ResponseEntity.ok(eventService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<EventResponse>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) LocalDateTime startFrom,
            @RequestParam(required = false) LocalDateTime startTo,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir
    ) {
        Page<EventResponse> result = eventService.searchEvents(
                title, categoryId, city, startFrom, startTo, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(result);
    }

    /**
     * GET /events/stats/bookings
     *
     * Statistica pubblica: numero prenotazioni CONFIRMED per evento (ordinato desc).
     *
     * @return lista statistiche
     */
    @GetMapping("/stats/bookings")
    public ResponseEntity<List<EventBookingStatsResponse>> getBookingsStats() {
        return ResponseEntity.ok(eventService.getConfirmedBookingsStatsByEvent());
    }

    /**
     * GET /events/{id}/weather/daily
     *
     * API esterna: previsione meteo giornaliera dell'evento (Open-Meteo),
     * basata su lat/lon della Location.
     */
    @GetMapping("/{id}/weather/daily")
    public ResponseEntity<List<DailyWeatherResponse>> getDailyWeather(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getDailyWeatherByEventId(id));
    }

    /**
     * GET /events/{id}/ticket-types
     *
     * Ritorna i TicketType associati all'evento.
     */
    @GetMapping("/{id}/ticket-types")
    public ResponseEntity<List<TicketTypeResponse>> getTicketTypesByEvent(@PathVariable Long id) {
        return ResponseEntity.ok(ticketTypeService.getByEventId(id));
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@RequestBody @Valid EventRequest request,
                                                Authentication authentication) {
        String organizerEmail = extractEmail(authentication);
        EventResponse created = eventService.create(request, organizerEmail);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> update(@PathVariable Long id,
                                                @RequestBody @Valid EventRequest request,
                                                Authentication authentication) {
        String organizerEmail = extractEmail(authentication);
        return ResponseEntity.ok(eventService.update(id, request, organizerEmail));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        String organizerEmail = extractEmail(authentication);
        eventService.delete(id, organizerEmail);
        return ResponseEntity.noContent().build();
    }

    private String extractEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new BadRequestException("Autenticazione mancante o non valida");
        }
        return authentication.getName();
    }
}

















