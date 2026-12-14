package com.carworld.identity.dto;

import com.carworld.identity.model.UserAccount;

public final class IdentityResponses {
    private IdentityResponses() {}

    public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserAccount user) {}
    public record MessageResponse(String message) {}
}
