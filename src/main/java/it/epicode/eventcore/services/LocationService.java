package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.requests.LocationRequest;
import it.epicode.eventcore.dto.responses.GeocodingResponse;
import it.epicode.eventcore.dto.responses.LocationResponse;
import it.epicode.eventcore.entities.Location;
import it.epicode.eventcore.exceptions.BadRequestException;
import it.epicode.eventcore.exceptions.NotFoundException;
import it.epicode.eventcore.repositories.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service per la gestione delle Location.
 * Contiene mapping Entity <-> DTO.
 *
 * Integrazione 3rd party API (Geocoding):
 * - se latitude/longitude non vengono fornite, vengono calcolate dalla city tramite GeocodingService
 * - se vengono fornite entrambe, vengono usate quelle passate dal client
 */
@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final GeocodingService geocodingService;

    /**
     * Costruttore con dependency injection.
     *
     * @param locationRepository repository Location
     * @param geocodingService service per ottenere coordinate (lat/lon) da una città
     */
    public LocationService(LocationRepository locationRepository,
                           GeocodingService geocodingService) {
        this.locationRepository = locationRepository;
        this.geocodingService = geocodingService;
    }

    /**
     * Ritorna tutte le location.
     *
     * @return lista di LocationResponse
     */
    public List<LocationResponse> getAll() {
        return locationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Ritorna una location per id.
     *
     * @param id id location
     * @return LocationResponse
     */
    public LocationResponse getById(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Location con id " + id + " non trovata"));
        return toResponse(location);
    }

    /**
     * Crea una nuova location.
     * Se latitude/longitude non sono presenti, le calcola via geocoding sulla city.
     *
     * @param request dati in input
     * @return LocationResponse creata
     */
    public LocationResponse create(LocationRequest request) {
        Location location = new Location();
        applyRequest(location, request);
        Location saved = locationRepository.save(location);
        return toResponse(saved);
    }

    /**
     * Aggiorna una location esistente.
     *
     * @param id id location
     * @param request dati aggiornati
     * @return LocationResponse aggiornata
     */
    public LocationResponse update(Long id, LocationRequest request) {
        Location existing = locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Location con id " + id + " non trovata"));

        applyRequest(existing, request);

        Location saved = locationRepository.save(existing);
        return toResponse(saved);
    }

    /**
     * Elimina una location.
     *
     * @param id id location
     */
    public void delete(Long id) {
        Location existing = locationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Location con id " + id + " non trovata"));
        locationRepository.delete(existing);
    }

    /**
     * Mapping Entity -> Response DTO.
     */
    private LocationResponse toResponse(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getCity(),
                location.getAddress(),
                location.getCapacity(),
                location.getLatitude(),
                location.getLongitude()
        );
    }

    /**
     * Applica i dati della request all'entity (usato sia per create che update).
     * Integra Geocoding:
     * - se lat/lon vengono passate (entrambe), usa quelle
     * - se lat/lon non vengono passate, prova a calcolarle dalla city
     *
     * @param location entity da modificare
     * @param request request in input
     */
    private void applyRequest(Location location, LocationRequest request) {
        location.setName(request.getName());
        location.setCity(request.getCity());
        location.setAddress(request.getAddress());
        location.setCapacity(request.getCapacity());

        Double lat = request.getLatitude();
        Double lon = request.getLongitude();

        // O entrambe valorizzate, o nessuna
        if ((lat == null && lon != null) || (lat != null && lon == null)) {
            throw new BadRequestException(
                    "Latitude e longitude devono essere entrambe valorizzate, oppure entrambe assenti"
            );
        }

        // Se il client passa entrambe, le usiamo
        if (lat != null && lon != null) {
            location.setLatitude(lat);
            location.setLongitude(lon);
            return;
        }

        // Se non vengono passate coordinate:
        // - se l'entity non ha coordinate, facciamo geocoding sulla city
        // - se l'entity ha già coordinate, le manteniamo
        if (location.getLatitude() == null || location.getLongitude() == null) {

            List<GeocodingResponse> results =
                    geocodingService.searchCity(request.getCity());

            if (results.isEmpty()) {
                throw new BadRequestException(
                        "Impossibile calcolare coordinate per la città: " + request.getCity()
                );
            }

            GeocodingResponse geo = results.get(0);
            location.setLatitude(geo.getLatitude());
            location.setLongitude(geo.getLongitude());
        }
    }
}


