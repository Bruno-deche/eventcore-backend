package it.epicode.eventcore.controllers;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import it.epicode.eventcore.dto.requests.CreateStripeCheckoutSessionRequest;
import it.epicode.eventcore.dto.responses.StripeCheckoutSessionResponse;
import it.epicode.eventcore.entities.Booking;
import it.epicode.eventcore.services.StripePaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST per l'integrazione pagamenti Stripe.
 */
@RestController
@RequestMapping("/payments/stripe")
public class StripePaymentController {

    private final StripePaymentService stripePaymentService;

    public StripePaymentController(StripePaymentService stripePaymentService) {
        this.stripePaymentService = stripePaymentService;
    }

    /**
     * Crea una Checkout Session Stripe per pagare una prenotazione.
     *
     * @param request payload con bookingId e url di redirect
     * @return sessionId e checkoutUrl
     * @throws StripeException se Stripe risponde con errore
     */
    @PostMapping("/checkout-session")
    public ResponseEntity<StripeCheckoutSessionResponse> createCheckoutSession(
            @Valid @RequestBody CreateStripeCheckoutSessionRequest request
    ) throws StripeException {

        Session session = stripePaymentService.createCheckoutSession(
                request.getBookingId(),
                request.getSuccessUrl(),
                request.getCancelUrl()
        );

        return ResponseEntity.ok(new StripeCheckoutSessionResponse(session.getId(), session.getUrl()));
    }

    /**
     * Recupera lo stato pagamento della sessione e aggiorna la booking se risulta pagata.
     *
     * @param sessionId session id Stripe
     * @return booking aggiornata
     * @throws StripeException se Stripe risponde con errore
     */
    @GetMapping("/sync")
    public ResponseEntity<Booking> syncPayment(@RequestParam String sessionId) throws StripeException {
        return ResponseEntity.ok(stripePaymentService.syncBookingPaymentStatus(sessionId));
    }
}
