package com.carworld.order.service;

import com.carworld.order.dto.CatalogVehicle;
import com.carworld.order.dto.CreateOrderRequest;
import com.carworld.order.exception.OrderNotFoundException;
import com.carworld.order.exception.VehicleNotFoundException;
import com.carworld.order.model.Order;
import com.carworld.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository repository;
    private final CatalogClient catalogClient;

    public OrderService(OrderRepository repository, CatalogClient catalogClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
    }

    public Order create(UUID userId, CreateOrderRequest request, String accessToken) {
        String condition = request.condition().trim().toLowerCase();
        if (!condition.equals("new") && !condition.equals("used")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "condition must be new or used");
        }
        CatalogVehicle vehicle = catalogClient.findVehicle(condition, request.vehicleName(), accessToken)
                .orElseThrow(() -> new VehicleNotFoundException(String.format("There is no vehicle present with the name: %s for booking", request.vehicleName())));

        return repository.create(userId, vehicle.id(), vehicle.price());
    }

    public List<Order> list(UUID userId) { return repository.findByUserId(userId); }

    public Order get(UUID userId, UUID orderId) {
        return repository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found for the order id: " + orderId));
    }

    public Order cancel(UUID userId, UUID orderId) {
        return repository.cancelPending(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Order is missing or is no longer awaiting payment"));
    }
}
