package com.juan.barberia.dto.barber;

public record BarberResponse(
        Long id,
        String name,
        Boolean active
) {}
