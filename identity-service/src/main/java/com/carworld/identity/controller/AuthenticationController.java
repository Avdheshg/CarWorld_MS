package com.carworld.identity.controller;

import com.carworld.identity.dto.IdentityRequests.ForgotPasswordRequest;
import com.carworld.identity.dto.IdentityRequests.LoginRequest;
import com.carworld.identity.dto.IdentityRequests.RegisterRequest;
import com.carworld.identity.dto.IdentityRequests.ResetPasswordRequest;
import com.carworld.identity.dto.IdentityResponses.AuthResponse;
import com.carworld.identity.dto.IdentityResponses.MessageResponse;
import com.carworld.identity.service.IdentityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    private final IdentityService identity;

    public AuthenticationController(IdentityService identity) {
        this.identity = identity;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(identity.register(request.name(), request.email(),
                request.password(), request.passwordConfirm()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return identity.login(request.email(), request.password());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Access tokens are stateless; clients log out by deleting their copy.
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return new MessageResponse(identity.requestPasswordReset(request.email()));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        identity.resetPassword(request.token(), request.password(), request.passwordConfirm());
        return ResponseEntity.noContent().build();
    }
}
