package com.juan.barberia.dto.service;

public record ServiceItemResponse(
        Long id,
        String name,
        Integer durationMinutes,
        Boolean active
) {}
