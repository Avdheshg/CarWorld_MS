package com.carworld.payment.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Payment(UUID id, UUID orderId, UUID userId, BigDecimal amount, String currency,
                      String status, String stripeSessionId, String checkoutUrl, Instant createdAt, Instant updatedAt) {}
