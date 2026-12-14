package com.carworld.identity.model;

import java.time.Instant;
import java.util.UUID;

public record UserAccount(UUID id, String name, String email, Instant createdAt) {}
