package it.epicode.eventcore.dto.responses;

import java.time.LocalDate;

/**
 * DTO per la previsione meteo giornaliera.
 */
public class DailyWeatherResponse {

    private LocalDate date;
    private Double minTemperature;
    private Double maxTemperature;
    private Integer weatherCode;

    public DailyWeatherResponse() {
    }

    public DailyWeatherResponse(LocalDate date, Double minTemperature, Double maxTemperature, Integer weatherCode) {
        this.date = date;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.weatherCode = weatherCode;
    }

    public LocalDate getDate() {
        return date;
    }

    public Double getMinTemperature() {
        return minTemperature;
    }

    public Double getMaxTemperature() {
        return maxTemperature;
    }

    public Integer getWeatherCode() {
        return weatherCode;
    }
}
