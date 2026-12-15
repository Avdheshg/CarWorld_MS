package com.carworld.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CatalogVehicle(UUID id, String condition, String brand, String name, BigDecimal price) {}
