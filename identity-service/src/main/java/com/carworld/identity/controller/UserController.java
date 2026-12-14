package com.carworld.identity.controller;

import com.carworld.identity.model.UserAccount;
import com.carworld.identity.service.IdentityService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final IdentityService identity;

    public UserController(IdentityService identity) {
        this.identity = identity;
    }

    @GetMapping("/me")
    public UserAccount getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        return identity.getProfile(jwt.getSubject());
    }
}
