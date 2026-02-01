package it.epicode.eventcore.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO per richiedere la creazione di una Stripe Checkout Session.
 */
public class CreateStripeCheckoutSessionRequest {

    @NotNull(message = "bookingId è obbligatorio")
    private Long bookingId;

    @NotBlank(message = "successUrl è obbligatorio")
    private String successUrl;

    @NotBlank(message = "cancelUrl è obbligatorio")
    private String cancelUrl;

    public CreateStripeCheckoutSessionRequest() {}

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public String getSuccessUrl() { return successUrl; }
    public void setSuccessUrl(String successUrl) { this.successUrl = successUrl; }

    public String getCancelUrl() { return cancelUrl; }
    public void setCancelUrl(String cancelUrl) { this.cancelUrl = cancelUrl; }
}
