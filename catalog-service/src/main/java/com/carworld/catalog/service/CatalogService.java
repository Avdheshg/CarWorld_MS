package com.carworld.catalog.service;

import com.carworld.catalog.exception.CarNotFoundException;
import com.carworld.catalog.model.Vehicle;
import com.carworld.catalog.model.VehicleCondition;
import com.carworld.catalog.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.math.BigDecimal;

@Service
public class CatalogService {
    private final VehicleRepository repository;

    public CatalogService(VehicleRepository repository) {
        this.repository = repository;
    }

    public VehiclePage list(VehicleCondition condition, String brand, String bodyType, String fuelType,
                            BigDecimal minPrice, BigDecimal maxPrice,
                            BigDecimal minMileage, BigDecimal maxMileage,
                            String sort, int page, int size) {
        long total = repository.count(condition, brand, bodyType, fuelType, minPrice, maxPrice, minMileage, maxMileage);
        int offset = (page - 1) * size;
        List<Vehicle> vehicles = repository.findPage(condition, brand, bodyType, fuelType,
                minPrice, maxPrice, minMileage, maxMileage, sort, size, offset);
        return new VehiclePage(vehicles, page, size, total, (int) Math.ceil((double) total / size));
    }

    public Vehicle get(VehicleCondition condition, String name) {
        return repository.findByName(condition, name)
                .orElseThrow(() -> new CarNotFoundException("Car not found with the name: ", name));
    }

    public record VehiclePage(List<Vehicle> items, int page, int size, long totalItems, int totalPages) {}
}
