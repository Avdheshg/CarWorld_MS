package com.carworld.payment.service;

import com.carworld.payment.dto.OrderResponse;
import com.carworld.payment.dto.PaymentRequests.CheckoutResponse;
import com.carworld.payment.exception.InvalidCurrencyException;
import com.carworld.payment.exception.InvalidOrderStateException;
import com.carworld.payment.exception.OrderNotFoundException;
import com.carworld.payment.model.Payment;
import com.carworld.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository payments;
    private final OrderClient orders;
    private final StripeCheckoutClient stripe;

    public PaymentService(PaymentRepository payments, OrderClient orders, StripeCheckoutClient stripe) {
        this.payments = payments;
        this.orders = orders;
        this.stripe = stripe;
    }

    public CheckoutResponse create(UUID userId, UUID orderId, String accessToken) {
        log.info("Creating payment Checkout Session for order {} and user {}", orderId, userId);
        OrderResponse order = orders.getOrder(orderId, accessToken);

        ensureOrderPresent(order, userId);
        ensurePaymentStatusIsPendingPayment(order);
        ensureValidCurrency(order);

        Payment prior = payments.findByOrder(orderId).orElse(null);

        if (prior != null && "PENDING".equals(prior.status())) {
            log.info("Reusing pending payment {} Checkout Session for order {}", prior.id(), orderId);
            return new CheckoutResponse(prior.id(), orderId, prior.checkoutUrl(), prior.status());
        }

        // Catalog and Order prices are expressed in lakhs; Stripe expects the currency's minor unit (rupees).
        long rupees;

        try {
            rupees = order.amount().multiply(new BigDecimal("100000")).setScale(0, RoundingMode.UNNECESSARY).longValueExact();
        } catch (ArithmeticException ex) {
            log.warn("Payment request rejected because order {} amount cannot be converted to whole rupees", orderId);
            throw new InvalidCurrencyException("Order amount cannot be represented in rupees");
        }

        ensureValidAmount(rupees);

        StripeCheckoutClient.Session session = stripe.create(orderId, rupees, order.currency());

        Payment saved = payments.create(orderId, userId, order.amount(), order.currency(), session.id(), session.url());

        // TODO: Session creation does not confirm payment. Replace this temporary completion
        // with verified Stripe webhook confirmation before relying on payment status in production.
        orders.markPaid(orderId, session.id(), accessToken);
        log.info("Created payment {} for order {} with status {} and Stripe Checkout Session {}",
                saved.id(), orderId, saved.status(), session.id());

        return new CheckoutResponse(saved.id(), orderId, saved.checkoutUrl(), saved.status());
    }

    private void ensureOrderPresent(OrderResponse order, UUID userId) {
        if (! order.userId().equals(userId)) {
            log.warn("Payment request rejected because order {} does not belong to user {}", order.id(), userId);
            throw new OrderNotFoundException("There is no order present for the given user!!");
        }
    }

    private void ensurePaymentStatusIsPendingPayment(OrderResponse order) {
        if (! "PENDING_PAYMENT".equals(order.status())) {
            log.warn("Payment request rejected for order {} with status {}", order.id(), order.status());
            throw new InvalidOrderStateException("Invalid order state: This order is not awaiting payment.");
        }
    }

    private void ensureValidCurrency(OrderResponse order) {
        if (! "INR".equalsIgnoreCase(order.currency())) {
            log.warn("Payment request rejected for order {} with unsupported currency {}", order.id(), order.currency());
            throw new InvalidCurrencyException("Only INR orders are supported");
        }
    }

    private void ensureValidAmount(long rupees) {
        if (rupees <= 0) {
            log.warn("Payment request rejected because converted order amount is not positive");
            throw new InvalidCurrencyException("Order amount must be positive");
        }
    }
}
