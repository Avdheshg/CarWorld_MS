package com.carworld.payment.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public final class PaymentRequests {
    private PaymentRequests() {}
    public record CreatePayment(@NotNull UUID orderId) {}
    public record CheckoutResponse(UUID paymentId, UUID orderId, String checkoutUrl, String status) {}
}
