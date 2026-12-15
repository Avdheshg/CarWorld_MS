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

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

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
}
