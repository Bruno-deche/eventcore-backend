package it.epicode.eventcore.dto.responses;

/**
 * DTO di output per una Location.
 */
public class LocationResponse {

    private Long id;
    private String name;
    private String city;
    private String address;
    private Integer capacity;
    private Double latitude;
    private Double longitude;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public LocationResponse() {
    }

    public LocationResponse(Long id,
                            String name,
                            String city,
                            String address,
                            Integer capacity,
                            Double latitude,
                            Double longitude) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.capacity = capacity;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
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

    public void setId(Long id) {
        this.id = id;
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
