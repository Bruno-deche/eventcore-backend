package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.TicketTypeRequest;
import it.epicode.eventcore.dto.responses.TicketTypeResponse;
import it.epicode.eventcore.entities.Event;
import it.epicode.eventcore.entities.FreeTicketType;
import it.epicode.eventcore.entities.PaidTicketType;
import it.epicode.eventcore.entities.TicketType;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.EventRepository;
import it.epicode.eventcore.repositories.TicketTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service per la gestione dei TicketType.
 *
 * Contiene:
 * - mapping Entity <-> DTO
 * - logiche specifiche FREE/PAID
 * - metodi READ con @Transactional(readOnly=true) per compatibilità con open-in-view=false
 */
@Service
public class TicketTypeService {

    private final TicketTypeRepository ticketTypeRepository;
    private final EventRepository eventRepository;

    /**
     * Costruttore con Dependency Injection.
     *
     * @param ticketTypeRepository repository ticket types
     * @param eventRepository repository eventi
     */
    public TicketTypeService(TicketTypeRepository ticketTypeRepository, EventRepository eventRepository) {
        this.ticketTypeRepository = ticketTypeRepository;
        this.eventRepository = eventRepository;
    }

    /**
     * Ritorna tutti i ticket.
     *
     * @return lista TicketTypeResponse
     */
    @Transactional(readOnly = true)
    public List<TicketTypeResponse> getAll() {
        return ticketTypeRepository.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * Ritorna tutti i ticket type associati a un evento.
     * Serve per endpoint: GET /events/{eventId}/ticket-types
     *
     * Importante (Step 8):
     * - con open-in-view=false, durante il mapping a DTO potresti leggere ticketType.getEvent().getId()
     * - per evitare LazyInitializationException, usiamo una query con JOIN FETCH dell'evento.
     *
     * @param eventId id evento
     * @return lista TicketTypeResponse
     */
    @Transactional(readOnly = true)
    public List<TicketTypeResponse> getByEventId(Long eventId) {

        // errore pulito se evento inesistente
        eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event con id " + eventId + " non trovato"));

        // fetch join dell'evento per evitare lazy durante il mapping
        return ticketTypeRepository.findByEventIdFetchEvent(eventId).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Ritorna un ticket per id.
     *
     * @param id id ticket
     * @return TicketTypeResponse
     */
    @Transactional(readOnly = true)
    public TicketTypeResponse getById(Long id) {
        TicketType ticketType = ticketTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("TicketType con id " + id + " non trovato"));
        return toResponse(ticketType);
    }

    /**
     * Crea un ticket type (FREE o PAID).
     *
     * @param request input
     * @return TicketTypeResponse creato
     */
    @Transactional
    public TicketTypeResponse create(TicketTypeRequest request) {
        TicketType ticketType = buildFromKind(request.getKind());
        applyRequest(ticketType, request);
        return toResponse(ticketTypeRepository.save(ticketType));
    }

    /**
     * Aggiorna un ticket type.
     * Non consente di cambiare "kind" per evitare incoerenze (FREE <-> PAID) durante update.
     *
     * @param id id ticket
     * @param request input
     * @return TicketTypeResponse aggiornato
     */
    @Transactional
    public TicketTypeResponse update(Long id, TicketTypeRequest request) {
        TicketType existing = ticketTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("TicketType con id " + id + " non trovato"));

        validateKindNotChanged(existing, request.getKind());

        applyRequest(existing, request);
        return toResponse(ticketTypeRepository.save(existing));
    }

    /**
     * Elimina un ticket type.
     *
     * @param id id ticket
     */
    @Transactional
    public void delete(Long id) {
        TicketType existing = ticketTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("TicketType con id " + id + " non trovato"));
        ticketTypeRepository.delete(existing);
    }

    /**
     * Costruisce l'istanza corretta in base al kind.
     *
     * @param kind FREE o PAID
     * @return entity concreta
     */
    private TicketType buildFromKind(String kind) {
        if (kind == null) {
            throw new BadRequestException("kind obbligatorio (FREE o PAID)");
        }
        String normalized = kind.trim().toUpperCase();

        return switch (normalized) {
            case "FREE" -> new FreeTicketType();
            case "PAID" -> new PaidTicketType();
            default -> throw new BadRequestException("kind non valido: " + kind + ". Usa FREE o PAID.");
        };
    }

    /**
     * Impedisce il cambio di tipo in update.
     *
     * @param existing entity esistente
     * @param requestedKind kind richiesto
     */
    private void validateKindNotChanged(TicketType existing, String requestedKind) {
        String normalized = requestedKind == null ? "" : requestedKind.trim().toUpperCase();

        boolean isExistingFree = existing instanceof FreeTicketType;
        boolean isExistingPaid = existing instanceof PaidTicketType;

        if (isExistingFree && !"FREE".equals(normalized)) {
            throw new BadRequestException("Non puoi cambiare kind da FREE a " + normalized + ". Crea un nuovo TicketType.");
        }
        if (isExistingPaid && !"PAID".equals(normalized)) {
            throw new BadRequestException("Non puoi cambiare kind da PAID a " + normalized + ". Crea un nuovo TicketType.");
        }
    }

    /**
     * Mapping Entity -> Response.
     *
     * @param ticketType entity
     * @return response
     */
    private TicketTypeResponse toResponse(TicketType ticketType) {
        Long eventId = ticketType.getEvent() != null ? ticketType.getEvent().getId() : null;

        String kind = (ticketType instanceof FreeTicketType) ? "FREE" : "PAID";
        BigDecimal serviceFee = null;

        if (ticketType instanceof PaidTicketType paid) {
            serviceFee = paid.getServiceFee();
        }

        return new TicketTypeResponse(
                ticketType.getId(),
                kind,
                ticketType.getName(),
                ticketType.getPrice(),
                serviceFee,
                ticketType.getQuantityAvailable(),
                eventId
        );
    }

    /**
     * Applica i dati della request all'entity (create/update).
     * Regole:
     * - FREE -> price = 0 e serviceFee ignorata
     * - PAID -> price deve essere > 0 (controllo business)
     *
     * @param ticketType entity concreta
     * @param request request
     */
    private void applyRequest(TicketType ticketType, TicketTypeRequest request) {
        if (request.getEventId() == null) {
            throw new BadRequestException("eventId obbligatorio");
        }

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new NotFoundException("Event con id " + request.getEventId() + " non trovato"));

        ticketType.setName(request.getName());
        ticketType.setQuantityAvailable(request.getQuantityAvailable());
        ticketType.setEvent(event);

        if (ticketType instanceof FreeTicketType) {
            ticketType.setPrice(BigDecimal.ZERO);
            return;
        }

        // PAID
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Per i ticket PAID il prezzo deve essere > 0");
        }
        ticketType.setPrice(request.getPrice());

        if (ticketType instanceof PaidTicketType paid) {
            paid.setServiceFee(request.getServiceFee());
        }
    }
}



