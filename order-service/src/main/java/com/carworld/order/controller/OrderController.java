package com.carworld.order.controller;

import com.carworld.order.dto.CreateOrderRequest;
import com.carworld.order.model.Order;
import com.carworld.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import com.carworld.order.repository.OrderRepository;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;
    private final OrderRepository repository;
    private final String paymentServiceToken;

    public OrderController(OrderService service, OrderRepository repository,
                           @Value("${payment.service-token}") String paymentServiceToken) {
        this.service = service;
        this.repository = repository;
        this.paymentServiceToken = paymentServiceToken;
    }

    @PostMapping
    public Order create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateOrderRequest request) {
        return service.create(UUID.fromString(jwt.getSubject()), request, jwt.getTokenValue());
    }

    @GetMapping
    public List<Order> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(UUID.fromString(jwt.getSubject()));
    }

    @GetMapping("/{id}")
    public Order get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.get(UUID.fromString(jwt.getSubject()), id);
    }

    @PatchMapping("/{id}/cancel")
    public Order cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.cancel(UUID.fromString(jwt.getSubject()), id);
    }

    @PostMapping("/internal/{id}/paid")
    public Order markPaid(@PathVariable UUID id, @RequestHeader("X-Payment-Service-Token") String token,
                          @RequestParam String paymentReference) {
        if (!MessageDigest.isEqual(paymentServiceToken.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid service token");
        }
        return repository.markPaid(id, paymentReference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Order is missing or is no longer awaiting payment"));
    }
}
