package com.juan.barberia.dto.auth;

public record AuthMeResponse(
        String email,
        String role
) {}
