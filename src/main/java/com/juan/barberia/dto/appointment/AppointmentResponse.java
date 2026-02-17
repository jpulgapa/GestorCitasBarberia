package com.juan.barberia.dto.appointment;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long barberId,
        Long serviceId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String userName
) {}
