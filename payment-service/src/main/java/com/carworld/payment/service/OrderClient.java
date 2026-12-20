package com.carworld.payment.service;

import com.carworld.payment.dto.OrderResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.InvalidUrlException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@Component
public class OrderClient {

    private final RestClient client;
    private final String paymentServiceToken;

    public OrderClient(@Value("${order.base-url}") String baseUrl,
                       @Value("${payment.service-token}") String paymentServiceToken) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
        this.paymentServiceToken = paymentServiceToken;
    }

    public OrderResponse getOrder(UUID orderId, String token) {
        try {
            return client.get().uri("/api/v1/orders/{id}", orderId).header("Authorization", "Bearer " + token)
                    .retrieve().body(OrderResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
    }

    public void markPaid(UUID orderId, String sessionId, String accessToken) {
        try {
            client.post().uri(UriComponentsBuilder
                            .fromUriString("/api/v1/orders/internal/{id}/paid")
                            .queryParam("paymentReference", sessionId).build(orderId))
                    .header("X-Payment-Service-Token", paymentServiceToken)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken).retrieve().toBodilessEntity();
        } catch (Exception e) {
            throw e;
        }
    }

}
