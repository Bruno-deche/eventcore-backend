package it.epicode.eventcore.entities;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entity che rappresenta una location fisica in cui possono svolgersi eventi.
 * Una location può ospitare più eventi.
 */
@Entity
@Table(name = "locations")
public class Location {

    /**
     * Identificativo univoco della location.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome della location (es. Auditorium, Teatro, Palazzetto).
     */
    @Column(nullable = false)
    private String name;

    /**
     * Indirizzo della location.
     */
    @Column(nullable = false)
    private String address;

    /**
     * Città in cui si trova la location.
     */
    @Column(nullable = false)
    private String city;

    /**
     * Latitudine geografica della location.
     * Verrà valorizzata tramite API di geocoding.
     */
    private Double latitude;

    /**
     * Longitudine geografica della location.
     * Verrà valorizzata tramite API di geocoding.
     */
    private Double longitude;

    /**
     * Capacità massima di persone della location.
     */
    private Integer capacity;

    /**
     * Eventi associati a questa location.
     */
    @OneToMany(mappedBy = "location")
    private List<Event> events;

    /**
     * Costruttore vuoto richiesto da JPA.
     */
    public Location() {
    }

    /**
     * Costruttore completo.
     */
    public Location(String name, String address, String city, Double latitude, Double longitude, Integer capacity) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacity = capacity;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }
}
