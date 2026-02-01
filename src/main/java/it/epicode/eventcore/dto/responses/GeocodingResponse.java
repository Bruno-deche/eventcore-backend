package it.epicode.eventcore.dto.responses;

/**
 * DTO di risposta per l'API di geocoding.
 */
public class GeocodingResponse {

    private String name;
    private Double latitude;
    private Double longitude;
    private String country;

    public GeocodingResponse() {
        // costruttore vuoto per Jackson
    }

    public String getName() {
        return name;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getCountry() {
        return country;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}


