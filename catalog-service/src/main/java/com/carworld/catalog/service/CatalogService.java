package com.carworld.catalog.service;

import com.carworld.catalog.exception.CarNotFoundException;
import com.carworld.catalog.model.Vehicle;
import com.carworld.catalog.model.VehicleCondition;
import com.carworld.catalog.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.math.BigDecimal;

@Service
public class CatalogService {
    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private final VehicleRepository repository;

    public CatalogService(VehicleRepository repository) {
        this.repository = repository;
    }

    public VehiclePage list(VehicleCondition condition, String brand, String bodyType, String fuelType,
                            BigDecimal minPrice, BigDecimal maxPrice,
                            BigDecimal minMileage, BigDecimal maxMileage,
                            String sort, int page, int size) {
        log.debug("Catalog list filters: condition={}, brand={}, bodyType={}, fuelType={}, " +
                        "minPrice={}, maxPrice={}, minMileage={}, maxMileage={}, sort={}, page={}, size={}",
                condition, brand, bodyType, fuelType, minPrice, maxPrice, minMileage, maxMileage,
                sort == null ? "name" : sort, page, size);
        long total = repository.count(condition, brand, bodyType, fuelType, minPrice, maxPrice, minMileage, maxMileage);
        int offset = (page - 1) * size;
        List<Vehicle> vehicles = repository.findPage(condition, brand, bodyType, fuelType,
                minPrice, maxPrice, minMileage, maxMileage, sort, size, offset);
        log.info("Catalog list returned {} of {} {} vehicles (page={}, size={}, sort={})",
                vehicles.size(), total, condition, page, size, sort == null ? "name" : sort);
        return new VehiclePage(vehicles, page, size, total, (int) Math.ceil((double) total / size));
    }

    public Vehicle get(VehicleCondition condition, String name) {
        Vehicle vehicle = repository.findByName(condition, name)
                .orElseThrow(() -> new CarNotFoundException("Car not found with the name: ", name));
        log.info("Catalog detail returned {} vehicle '{}': {}", condition, name, vehicle.id());
        return vehicle;
    }

    public record VehiclePage(List<Vehicle> items, int page, int size, long totalItems, int totalPages) {}
}
