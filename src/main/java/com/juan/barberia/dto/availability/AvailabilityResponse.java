package com.juan.barberia.dto.availability;

import java.time.LocalDateTime;
import java.util.List;

public record AvailabilityResponse(
        Long barberId,
        LocalDateTime from,
        LocalDateTime to,
        int slotMinutes,
        List<LocalDateTime> available
) {}
