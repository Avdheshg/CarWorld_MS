package com.carworld.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(UUID id, UUID userId, UUID vehicleId, BigDecimal amount, String currency, String status) {}
