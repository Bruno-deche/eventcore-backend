package it.epicode.eventcore.dto.responses;

/**
 * DTO di output per statistiche prenotazioni per evento.
 *
 * <p>Usato da: GET /events/stats/bookings</p>
 */
public class EventBookingStatsResponse {

    private Long eventId;
    private String eventTitle;
    private Long confirmedBookings;

    /**
     * Costruttore usato direttamente nella JPQL (SELECT new ...).
     *
     * @param eventId id evento
     * @param eventTitle titolo evento
     * @param confirmedBookings numero prenotazioni confermate
     */
    public EventBookingStatsResponse(Long eventId, String eventTitle, Long confirmedBookings) {
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.confirmedBookings = confirmedBookings;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public Long getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public void setConfirmedBookings(Long confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }
}
