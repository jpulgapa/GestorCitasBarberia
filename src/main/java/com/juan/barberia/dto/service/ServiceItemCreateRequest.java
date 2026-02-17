package com.juan.barberia.dto.service;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ServiceItemCreateRequest(
        @NotBlank String name,
        @NotNull @Min(5) Integer durationMinutes
) {}
