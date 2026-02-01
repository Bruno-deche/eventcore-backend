package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.TicketTypeRequest;
import it.epicode.eventcore.dto.responses.TicketTypeResponse;
import it.epicode.eventcore.services.TicketTypeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST per la gestione dei TicketType.
 */
@RestController
@RequestMapping("/ticket-types")
public class TicketTypeController {

    private final TicketTypeService ticketTypeService;

    /**
     * Costruttore con dependency injection.
     *
     * @param ticketTypeService service ticket type
     */
    public TicketTypeController(TicketTypeService ticketTypeService) {
        this.ticketTypeService = ticketTypeService;
    }

    @GetMapping
    public List<TicketTypeResponse> getAll() {
        return ticketTypeService.getAll();
    }

    @GetMapping("/{id}")
    public TicketTypeResponse getById(@PathVariable Long id) {
        return ticketTypeService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketTypeResponse create(@Valid @RequestBody TicketTypeRequest request) {
        return ticketTypeService.create(request);
    }

    @PutMapping("/{id}")
    public TicketTypeResponse update(@PathVariable Long id, @Valid @RequestBody TicketTypeRequest request) {
        return ticketTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ticketTypeService.delete(id);
    }
}
