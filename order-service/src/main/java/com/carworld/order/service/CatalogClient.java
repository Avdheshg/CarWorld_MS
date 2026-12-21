package com.carworld.order.service;

import com.carworld.order.dto.CatalogVehicle;
import com.carworld.order.exception.VehicleNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Component
public class CatalogClient {
    private static final Logger log = LoggerFactory.getLogger(CatalogClient.class);
    private final RestClient restClient;

    public CatalogClient(@Value("${catalog.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Optional<CatalogVehicle> findVehicle(String condition, String name, String accessToken) {
        try {
            CatalogVehicle vehicle = restClient.get()
                    .uri("/api/v1/catalog/{condition}/{name}", condition, name)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve().body(CatalogVehicle.class);
            if (vehicle == null) {
                log.warn("Catalog returned no vehicle for condition={} name={}", condition, name);
            } else {
                log.info("Catalog lookup found vehicle {} for condition={} name={}", vehicle.id(), condition, name);
            }
            return Optional.ofNullable(vehicle);
        } catch (HttpClientErrorException.NotFound exception) {
            log.warn("Catalog vehicle lookup returned not found for condition={} name={}", condition, name);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
        }
    }
}
