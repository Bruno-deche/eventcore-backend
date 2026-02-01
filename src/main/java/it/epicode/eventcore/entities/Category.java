package it.epicode.eventcore.entities;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entity che rappresenta una categoria di eventi
 * (es. MUSIC, TECH, SPORT, ART, FOOD).
 * Una categoria può essere associata a più eventi.
 */
@Entity
@Table(name = "categories")
public class Category {

    /**
     * Identificativo univoco della categoria.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome della categoria.
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Eventi associati a questa categoria.
     */
    @OneToMany(mappedBy = "category")
    private List<Event> events;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public Category() {
    }

    /**
     * Costruttore completo.
     *
     * @param name nome della categoria
     */
    public Category(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }
}
