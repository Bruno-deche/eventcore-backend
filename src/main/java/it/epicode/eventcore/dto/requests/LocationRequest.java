package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO di input per creare/aggiornare una Location.
 */
public class LocationRequest {

    @NotBlank(message = "Il nome della location è obbligatorio")
    @Size(max = 100, message = "Il nome può avere massimo 100 caratteri")
    private String name;

    @NotBlank(message = "La città è obbligatoria")
    @Size(max = 100, message = "La città può avere massimo 100 caratteri")
    private String city;

    @NotBlank(message = "L'indirizzo è obbligatorio")
    @Size(max = 150, message = "L'indirizzo può avere massimo 150 caratteri")
    private String address;

    @PositiveOrZero(message = "La capienza non può essere negativa")
    private Integer capacity;

    private Double latitude;

    private Double longitude;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public LocationRequest() {
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
