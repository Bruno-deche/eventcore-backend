package it.epicode.eventcore.entities;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.math.BigDecimal;

/**
 * TicketType a pagamento (PAID).
 *
 * <p>Regole d'esame / coerenza dati:
 * - Un ticket PAID deve avere un prezzo > 0
 * - La serviceFee (se presente) non può essere negativa
 *
 * <p>Defense in depth:
 * - Normalizzazione anche a livello entity (oltre che nel service).
 */
@Entity
@DiscriminatorValue("PAID")
public class PaidTicketType extends TicketType {

    /**
     * Fee di servizio opzionale (es. commissione piattaforma).
     */
    @Column(name = "service_fee", precision = 12, scale = 2)
    private BigDecimal serviceFee = BigDecimal.ZERO;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public PaidTicketType() {
        super();
    }

    /**
     * Fail-safe: normalizza i campi per evitare dati incoerenti nel DB.
     */
    @PrePersist
    @PreUpdate
    private void normalizePaidTicket() {

        // serviceFee: null -> 0, mai negativa
        if (serviceFee == null) {
            serviceFee = BigDecimal.ZERO;
        }
        if (serviceFee.compareTo(BigDecimal.ZERO) < 0) {
            serviceFee = BigDecimal.ZERO;
        }

        // prezzo: per PAID deve essere > 0 (se null o <= 0 lo rendiamo incoerente -> lo portiamo a 0.01)
        // Nota: idealmente il service deve validare e lanciare eccezione.
        // Qui facciamo solo "ultima rete di sicurezza" per non salvare valori assurdi.
        if (getPrice() == null || getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            setPrice(new BigDecimal("0.01"));
        }
    }

    /**
     * @return service fee opzionale
     */
    public BigDecimal getServiceFee() {
        return serviceFee;
    }

    /**
     * @param serviceFee service fee opzionale
     */
    public void setServiceFee(BigDecimal serviceFee) {
        this.serviceFee = serviceFee;
    }
}

