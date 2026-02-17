package com.juan.barberia.dto.auth;

public record AuthResponse(
        String tokenType,
        String accessToken,
        String role
) {}
