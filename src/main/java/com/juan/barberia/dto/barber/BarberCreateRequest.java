package com.juan.barberia.dto.barber;

import jakarta.validation.constraints.NotBlank;

public record BarberCreateRequest(
        @NotBlank String name
) {}
