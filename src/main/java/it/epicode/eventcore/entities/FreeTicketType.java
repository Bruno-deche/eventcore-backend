package it.epicode.eventcore.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.math.BigDecimal;

/**
 * TicketType gratuito (FREE).
 *
 * <p>Regola d'esame:
 * - Il prezzo di un ticket FREE deve essere sempre 0.
 *
 * <p>Defense in depth:
 * - Il prezzo viene forzato a 0 anche a livello entity
 *   (oltre che nel service), per evitare dati incoerenti.
 */
@Entity
@DiscriminatorValue("FREE")
public class FreeTicketType extends TicketType {

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public FreeTicketType() {
        super();
    }

    /**
     * Fail-safe: garantisce che il prezzo sia sempre 0
     * indipendentemente dal service o dal DTO.
     */
    @PrePersist
    @PreUpdate
    private void forceFreePrice() {
        setPrice(BigDecimal.ZERO);
    }
}

