package com.carworld.order.service;

import com.carworld.order.dto.CatalogVehicle;
import com.carworld.order.dto.CreateOrderRequest;
import com.carworld.order.exception.OrderNotFoundException;
import com.carworld.order.exception.VehicleNotFoundException;
import com.carworld.order.model.Order;
import com.carworld.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository repository;
    private final CatalogClient catalogClient;

    public OrderService(OrderRepository repository, CatalogClient catalogClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
    }

    public Order create(UUID userId, CreateOrderRequest request, String accessToken) {
        String condition = request.condition().trim().toLowerCase();
        log.info("Creating {} vehicle order for user {}", condition, userId);
        if (!condition.equals("new") && !condition.equals("used")) {
            log.warn("Order creation rejected for user {}: unsupported vehicle condition {}", userId, condition);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "condition must be new or used");
        }
        CatalogVehicle vehicle = catalogClient.findVehicle(condition, request.vehicleName(), accessToken)
                .orElseThrow(() -> new VehicleNotFoundException(String.format("There is no vehicle present with the name: %s for booking", request.vehicleName())));

        Order order = repository.create(userId, vehicle.id(), vehicle.price());
        log.info("Created order {} for user {} and vehicle {} with status {}",
                order.id(), userId, vehicle.id(), order.status());
        return order;
    }

    public List<Order> list(UUID userId) {
        List<Order> orders = repository.findByUserId(userId);
        log.info("Returned {} orders for user {}", orders.size(), userId);
        return orders;
    }

    public Order get(UUID userId, UUID orderId) {
        Order order = repository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found for the order id: " + orderId));
        log.info("Returned order {} for user {} with status {}", orderId, userId, order.status());
        return order;
    }

    public Order cancel(UUID userId, UUID orderId) {
        Order order = repository.cancelPending(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Order is missing or is no longer awaiting payment"));
        log.info("Cancelled order {} for user {}", orderId, userId);
        return order;
    }
}
