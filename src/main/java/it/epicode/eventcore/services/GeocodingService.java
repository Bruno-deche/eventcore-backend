package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.responses.GeocodingResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/**
 * Service per integrazione API esterna di geocoding.
 * Usa Open-Meteo Geocoding API.
 */
@Service
public class GeocodingService {

    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search?name={city}&count=5";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Ricerca coordinate geografiche a partire dal nome di una città.
     *
     * @param city nome città
     * @return lista di coordinate
     */
    public List<GeocodingResponse> searchCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City parameter is required");
        }

        GeocodingApiResponse response = restTemplate.getForObject(
                GEOCODING_URL,
                GeocodingApiResponse.class,
                city
        );

        if (response == null || response.getResults() == null) {
            return List.of();
        }

        return response.getResults();
    }

    /**
     * Classe interna per mappare la risposta dell'API Open-Meteo.
     */
    private static class GeocodingApiResponse {
        private List<GeocodingResponse> results;

        public List<GeocodingResponse> getResults() {
            return results;
        }

        public void setResults(List<GeocodingResponse> results) {
            this.results = results;
        }
    }
}



