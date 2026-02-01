package it.epicode.eventcore.services;

import it.epicode.eventcore.dto.responses.DailyWeatherResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service per integrazione API meteo esterna (Open-Meteo).
 *
 * <p>
 * Responsabilità:
 * - chiamare API esterna
 * - validare risposta
 * - trasformare dati in DTO applicativi
 *
 * <p>
 * In caso di problemi:
 * - input non valido -> IllegalArgumentException (400)
 * - risposta non valida / API down -> IllegalArgumentException (400 con messaggio chiaro)
 * </p>
 */
@Service
public class WeatherService {

    private static final String WEATHER_URL =
            "https://api.open-meteo.com/v1/forecast" +
                    "?latitude={lat}&longitude={lon}" +
                    "&daily=temperature_2m_min,temperature_2m_max,weathercode" +
                    "&timezone=auto";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Recupera la previsione meteo giornaliera.
     *
     * @param latitude latitudine evento
     * @param longitude longitudine evento
     * @return lista di DailyWeatherResponse
     */
    public List<DailyWeatherResponse> getDailyForecast(Double latitude, Double longitude) {

        // Validazione input
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitudine e longitudine sono obbligatorie");
        }

        Map<String, Object> response;
        try {
            response = restTemplate.getForObject(
                    WEATHER_URL,
                    Map.class,
                    latitude,
                    longitude
            );
        } catch (RestClientException ex) {
            throw new IllegalArgumentException("Servizio meteo non disponibile");
        }

        if (response == null || !response.containsKey("daily")) {
            throw new IllegalArgumentException("Risposta meteo non valida");
        }

        Map<String, Object> daily = castMap(response.get("daily"));

        List<String> dates = castList(daily.get("time"));
        List<Double> minTemps = castList(daily.get("temperature_2m_min"));
        List<Double> maxTemps = castList(daily.get("temperature_2m_max"));
        List<Integer> codes = castList(daily.get("weathercode"));

        if (dates.isEmpty()
                || minTemps.isEmpty()
                || maxTemps.isEmpty()
                || codes.isEmpty()
                || dates.size() != minTemps.size()
                || dates.size() != maxTemps.size()
                || dates.size() != codes.size()) {
            throw new IllegalArgumentException("Dati meteo incompleti o inconsistenti");
        }

        List<DailyWeatherResponse> result = new ArrayList<>();

        for (int i = 0; i < dates.size(); i++) {
            result.add(
                    new DailyWeatherResponse(
                            LocalDate.parse(dates.get(i)),
                            minTemps.get(i),
                            maxTemps.get(i),
                            codes.get(i)
                    )
            );
        }

        return result;
    }

    /**
     * Cast sicuro a Map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object value) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException("Formato risposta meteo non valido");
        }
        return (Map<String, Object>) value;
    }

    /**
     * Cast sicuro a List.
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> castList(Object value) {
        if (!(value instanceof List)) {
            throw new IllegalArgumentException("Formato risposta meteo non valido");
        }
        return (List<T>) value;
    }
}

