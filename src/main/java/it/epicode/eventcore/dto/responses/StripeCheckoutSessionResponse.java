package it.epicode.eventcore.dto.responses;

/**
 * DTO di risposta con i dati della Checkout Session Stripe creata.
 */
public class StripeCheckoutSessionResponse {

    private String sessionId;
    private String checkoutUrl;

    public StripeCheckoutSessionResponse() {}

    public StripeCheckoutSessionResponse(String sessionId, String checkoutUrl) {
        this.sessionId = sessionId;
        this.checkoutUrl = checkoutUrl;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getCheckoutUrl() { return checkoutUrl; }
    public void setCheckoutUrl(String checkoutUrl) { this.checkoutUrl = checkoutUrl; }
}
