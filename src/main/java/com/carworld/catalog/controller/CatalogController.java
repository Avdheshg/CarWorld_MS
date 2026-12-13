package com.carworld.catalog.controller;

import com.carworld.catalog.model.Vehicle;
import com.carworld.catalog.model.VehicleCondition;
import com.carworld.catalog.service.CatalogService;
import com.carworld.catalog.service.CatalogService.VehiclePage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {
    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/{condition}")
    public VehiclePage list(@PathVariable String condition,
                            @RequestParam(required = false) String brand,
                            @RequestParam(required = false) String bodyType,
                            @RequestParam(required = false) String fuelType,
                            @RequestParam(required = false) BigDecimal minPrice,
                            @RequestParam(required = false) BigDecimal maxPrice,
                            @RequestParam(required = false) BigDecimal minMileage,
                            @RequestParam(required = false) BigDecimal maxMileage,
                            @RequestParam(required = false) String sort,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "9") int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 1 and size must be between 1 and 100");
        }
        return service.list(VehicleCondition.fromPath(condition), brand, bodyType, fuelType,
                minPrice, maxPrice, minMileage, maxMileage, sort, page, size);
    }

    @GetMapping("/{condition}/{name}")
    public Vehicle get(@PathVariable String condition, @PathVariable String name) {
        return service.get(VehicleCondition.fromPath(condition), name);
    }
}
