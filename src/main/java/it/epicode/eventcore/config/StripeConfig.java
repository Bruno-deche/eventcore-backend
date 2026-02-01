package it.epicode.eventcore.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configurazione Stripe.
 * <p>
 * Inizializza la secret key globale usata dallo Stripe SDK.
 * La chiave viene letta da application.yml tramite variabile d'ambiente
 * (STRIPE_SECRET_KEY).
 * </p>
 *
 * <p>
 * Nota di sicurezza:
 * Stripe rifiuta chiavi che contengono whitespace (spazi o newline).
 * Per questo motivo la chiave viene sanificata con trim() e validata
 * prima dell'inizializzazione.
 * </p>
 */
@Configuration
public class StripeConfig {

    private static final Logger log = LoggerFactory.getLogger(StripeConfig.class);

    /**
     * Secret key Stripe letta da application.yml (env var STRIPE_SECRET_KEY).
     */
    @Value("${stripe.secret-key}")
    private String stripeSecretKey;

    /**
     * Inizializza Stripe con la secret key letta da configuration/environment.
     * Applica trim e blocca l'avvio se la key è mancante o non valida.
     */
    @PostConstruct
    public void init() {

        if (stripeSecretKey == null) {
            throw new IllegalStateException(
                    "Configurazione Stripe non valida: STRIPE_SECRET_KEY mancante."
            );
        }

        // Rimuove spazi e newline iniziali/finali
        String sanitizedKey = stripeSecretKey.trim();

        // Key vuota dopo trim
        if (sanitizedKey.isEmpty()) {
            throw new IllegalStateException(
                    "Configurazione Stripe non valida: STRIPE_SECRET_KEY vuota."
            );
        }

        // Whitespace interni (Stripe li rifiuta)
        if (sanitizedKey.matches(".*\\s+.*")) {
            throw new IllegalStateException(
                    "Configurazione Stripe non valida: STRIPE_SECRET_KEY contiene whitespace."
            );
        }

        // Inizializzazione Stripe SDK
        Stripe.apiKey = sanitizedKey;

        // Log sicuro (non stampa la key completa)
        log.info("Stripe configurato correttamente (secret key caricata)");
    }
}


