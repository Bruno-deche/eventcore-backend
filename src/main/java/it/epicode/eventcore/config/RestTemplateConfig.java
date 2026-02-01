package it.epicode.eventcore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configurazione del client HTTP RestTemplate.
 *
 * Usato per chiamare API esterne (Geocoding, Meteo)
 * nel punto 7 del progetto d'esame.
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Bean RestTemplate gestito da Spring.
     *
     * @return RestTemplate
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
