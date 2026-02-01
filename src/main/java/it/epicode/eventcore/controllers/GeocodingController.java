package it.epicode.eventcore.controllers;

import it.epicode.eventcore.dto.responses.GeocodingResponse;
import it.epicode.eventcore.services.GeocodingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller per integrazione API esterna di geocoding.
 */
@RestController
@RequestMapping("/geocoding")
public class GeocodingController {

    private final GeocodingService geocodingService;

    public GeocodingController(GeocodingService geocodingService) {
        this.geocodingService = geocodingService;
    }

    /**
     * Ricerca coordinate geografiche a partire dal nome di una città.
     *
     * @param city nome città
     * @return lista coordinate
     */
    @GetMapping("/search")
    public List<GeocodingResponse> search(@RequestParam String city) {
        return geocodingService.searchCity(city);
    }
}
