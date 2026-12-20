package com.carworld.payment.service;

import com.carworld.payment.dto.OrderResponse;
import com.carworld.payment.dto.PaymentRequests.CheckoutResponse;
import com.carworld.payment.exception.InvalidCurrencyException;
import com.carworld.payment.exception.InvalidOrderStateException;
import com.carworld.payment.exception.OrderNotFoundException;
import com.carworld.payment.model.Payment;
import com.carworld.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final OrderClient orders;
    private final StripeCheckoutClient stripe;

    public PaymentService(PaymentRepository payments, OrderClient orders, StripeCheckoutClient stripe) {
        this.payments = payments;
        this.orders = orders;
        this.stripe = stripe;
    }

    public CheckoutResponse create(UUID userId, UUID orderId, String accessToken) {
        OrderResponse order = orders.getOrder(orderId, accessToken);

        ensureOrderPresent(order, userId);
        ensurePaymentStatusIsPendingPayment(order);
        ensureValidCurrency(order);

        Payment prior = payments.findByOrder(orderId).orElse(null);

        if (prior != null && "PENDING".equals(prior.status()))
            return new CheckoutResponse(prior.id(), orderId, prior.checkoutUrl(), prior.status());

        // Catalog and Order prices are expressed in lakhs; Stripe expects the currency's minor unit (rupees).
        long rupees;

        try {
            rupees = order.amount().multiply(new BigDecimal("100000")).setScale(0, RoundingMode.UNNECESSARY).longValueExact();
        } catch (ArithmeticException ex) {
            throw new InvalidCurrencyException("Order amount cannot be represented in rupees");
        }

        ensureValidAmount(rupees);

        StripeCheckoutClient.Session session = stripe.create(orderId, rupees, order.currency());

        Payment saved = payments.create(orderId, userId, order.amount(), order.currency(), session.id(), session.url());

        // TODO: Session creation does not confirm payment. Replace this temporary completion
        // with verified Stripe webhook confirmation before relying on payment status in production.
        orders.markPaid(orderId, session.id(), accessToken);

        return new CheckoutResponse(saved.id(), orderId, saved.checkoutUrl(), saved.status());
    }

    private void ensureOrderPresent(OrderResponse order, UUID userId) {
        if (! order.userId().equals(userId)) {
            throw new OrderNotFoundException("There is no order present for the given user!!");
        }
    }

    private void ensurePaymentStatusIsPendingPayment(OrderResponse order) {
        if (! "PENDING_PAYMENT".equals(order.status())) {
            throw new InvalidOrderStateException("Invalid order state: This order is not awaiting payment.");
        }
    }

    private void ensureValidCurrency(OrderResponse order) {
        if (! "INR".equalsIgnoreCase(order.currency())) {
            throw new InvalidCurrencyException("Only INR orders are supported");
        }
    }

    private void ensureValidAmount(long rupees) {
        if (rupees <= 0) {
            throw new InvalidCurrencyException("Order amount must be positive");
        }
    }
}
