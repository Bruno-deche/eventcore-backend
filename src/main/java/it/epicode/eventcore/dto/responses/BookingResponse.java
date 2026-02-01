package it.epicode.eventcore.dto.responses;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO di output per una Booking.
 */
public class BookingResponse {

    private Long id;
    private LocalDateTime bookingDate;
    private String status;
    private BigDecimal totalPrice;

    private Long userId;
    private String userEmail;

    private Long eventId;
    private String eventTitle;

    private List<BookingItemResponse> items;

    /**
     * Costruttore vuoto richiesto da Jackson.
     */
    public BookingResponse() {
    }

    public BookingResponse(Long id,
                           LocalDateTime bookingDate,
                           String status,
                           BigDecimal totalPrice,
                           Long userId,
                           String userEmail,
                           Long eventId,
                           String eventTitle,
                           List<BookingItemResponse> items) {
        this.id = id;
        this.bookingDate = bookingDate;
        this.status = status;
        this.totalPrice = totalPrice;
        this.userId = userId;
        this.userEmail = userEmail;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public List<BookingItemResponse> getItems() {
        return items;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public void setItems(List<BookingItemResponse> items) {
        this.items = items;
    }
}
