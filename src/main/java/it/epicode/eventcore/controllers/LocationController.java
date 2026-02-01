package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.requests.LocationRequest;
import it.epicode.eventcore.dto.responses.LocationResponse;
import it.epicode.eventcore.services.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST per la gestione delle Location.
 */
@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    /**
     * Costruttore con dependency injection.
     *
     * @param locationService service location
     */
    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Lista tutte le location.
     *
     * @return lista di LocationResponse
     */
    @GetMapping
    public List<LocationResponse> getAll() {
        return locationService.getAll();
    }

    /**
     * Recupera una location per id.
     *
     * @param id id location
     * @return LocationResponse
     */
    @GetMapping("/{id}")
    public LocationResponse getById(@PathVariable Long id) {
        return locationService.getById(id);
    }

    /**
     * Crea una location.
     *
     * @param request payload validato
     * @return LocationResponse creata
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationResponse create(@Valid @RequestBody LocationRequest request) {
        return locationService.create(request);
    }

    /**
     * Aggiorna una location.
     *
     * @param id id location
     * @param request payload validato
     * @return LocationResponse aggiornata
     */
    @PutMapping("/{id}")
    public LocationResponse update(@PathVariable Long id, @Valid @RequestBody LocationRequest request) {
        return locationService.update(id, request);
    }

    /**
     * Elimina una location.
     *
     * @param id id location
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        locationService.delete(id);
    }
}
