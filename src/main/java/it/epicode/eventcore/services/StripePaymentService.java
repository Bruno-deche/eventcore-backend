package it.epicode.eventcore.services;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import it.epicode.eventcore.entities.Booking;
import it.epicode.eventcore.entities.BookingStatus;
import it.epicode.eventcore.exceptions.ResourceNotFoundException;
import it.epicode.eventcore.repositories.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service che integra Stripe per la gestione dei pagamenti delle prenotazioni.
 */
@Service
public class StripePaymentService {

    private final BookingRepository bookingRepository;

    /**
     * Costruttore con injection del repository.
     *
     * @param bookingRepository repository booking
     */
    public StripePaymentService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    /**
     * Crea una Stripe Checkout Session per pagare una booking.
     * Salva sessionId sulla Booking e lascia status PENDING fino a pagamento avvenuto.
     *
     * @param bookingId  id prenotazione
     * @param successUrl url di redirect dopo pagamento riuscito
     * @param cancelUrl  url di redirect dopo annullamento
     * @return session Stripe creata
     * @throws StripeException se Stripe risponde con errore
     */
    @Transactional
    public Session createCheckoutSession(Long bookingId, String successUrl, String cancelUrl) throws StripeException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking non trovata: " + bookingId));

        BigDecimal total = booking.getTotalPrice();
        if (total == null) {
            throw new IllegalStateException("TotalPrice nullo per booking " + bookingId);
        }

        long amountInCents = toCents(total);

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + "?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl)
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("eur")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Pagamento prenotazione #" + booking.getId())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                )
                .putMetadata("bookingId", String.valueOf(booking.getId()))
                .build();

        Session session = Session.create(params);

        booking.setStripeSessionId(session.getId());
        booking.setPaymentPaid(false);
        booking.setStatus(BookingStatus.PENDING);
        bookingRepository.save(booking);

        return session;
    }

    /**
     * Verifica lo stato della sessione su Stripe e, se risulta pagata, conferma la booking.
     *
     * @param sessionId id session Stripe
     * @return booking aggiornata
     * @throws StripeException se Stripe risponde con errore
     */
    @Transactional
    public Booking syncBookingPaymentStatus(String sessionId) throws StripeException {
        Booking booking = bookingRepository.findByStripeSessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking non trovata per sessionId: " + sessionId));

        Session session = Session.retrieve(sessionId);

        if ("paid".equalsIgnoreCase(session.getPaymentStatus())) {
            booking.setPaymentPaid(true);
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }

        return booking;
    }

    /**
     * Converte BigDecimal (es. 12.50) in centesimi (1250).
     *
     * @param amount importo in euro
     * @return importo in centesimi
     */
    private long toCents(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValueExact();
    }
}

