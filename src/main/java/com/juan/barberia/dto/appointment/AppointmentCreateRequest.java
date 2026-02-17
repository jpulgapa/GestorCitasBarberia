package com.juan.barberia.dto.appointment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record AppointmentCreateRequest(
        @NotNull @Positive Long barberId,
        @NotNull @Positive Long serviceId,
        @NotNull LocalDateTime startAt
) {}
