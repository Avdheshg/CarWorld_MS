package com.carworld.catalog.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record Vehicle(
        UUID id,
        VehicleCondition condition,
        String brand,
        String name,
        BigDecimal price,
        BigDecimal rating,
        String bodyType,
        BigDecimal mileage,
        Integer engine,
        String transmission,
        String fuelType,
        Integer seatingCapacity,
        String travel,
        String city,
        String emi,
        String summary,
        String coverLink,
        List<String> good,
        List<String> bad,
        List<String> images
) {}
