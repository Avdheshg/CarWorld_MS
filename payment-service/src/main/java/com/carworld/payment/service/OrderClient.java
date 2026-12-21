package com.carworld.payment.service;

import com.carworld.payment.dto.OrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(OrderClient.class);

    private final RestClient client;
    private final String paymentServiceToken;

    public OrderClient(@Value("${order.base-url}") String baseUrl,
                       @Value("${payment.service-token}") String paymentServiceToken) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
        this.paymentServiceToken = paymentServiceToken;
    }

    public OrderResponse getOrder(UUID orderId, String token) {
        try {
            OrderResponse order = client.get().uri("/api/v1/orders/{id}", orderId).header("Authorization", "Bearer " + token)
                    .retrieve().body(OrderResponse.class);
            log.info("Loaded order {} from Order Service with status {}", orderId,
                    order == null ? "unknown" : order.status());
            return order;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Order Service returned not found for order {}", orderId);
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
            log.info("Order Service marked order {} as paid", orderId);
        } catch (Exception e) {
            log.error("Order Service failed to mark order {} as paid", orderId, e);
            throw e;
        }
    }

}
