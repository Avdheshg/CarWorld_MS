package com.carworld.order.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Order(UUID id, UUID userId, UUID vehicleId, BigDecimal amount, String currency,
                    OrderStatus status, String paymentReference,
                    Instant createdAt, Instant updatedAt) {}
