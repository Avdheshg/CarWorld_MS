package com.carworld.order.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(@NotBlank String condition, @NotBlank String vehicleName) {}
