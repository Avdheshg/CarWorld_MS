package com.carworld.payment.controller;

import com.carworld.payment.dto.PaymentRequests.CreatePayment;
import com.carworld.payment.dto.PaymentRequests.CheckoutResponse;
import com.carworld.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService payments;

    public PaymentController(PaymentService payments) {
        this.payments = payments;
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreatePayment request) {
        return payments.create(UUID.fromString(jwt.getSubject()), request.orderId(), jwt.getTokenValue());
    }

}
