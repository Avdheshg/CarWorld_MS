package com.carworld.order.service;

import com.carworld.order.dto.CatalogVehicle;
import com.carworld.order.exception.VehicleNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Component
public class CatalogClient {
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

            return Optional.ofNullable(vehicle);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
        }
    }
}
