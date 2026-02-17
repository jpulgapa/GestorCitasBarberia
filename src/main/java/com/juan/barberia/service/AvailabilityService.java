package com.juan.barberia.service;

import com.juan.barberia.dto.availability.AvailabilityResponse;
import com.juan.barberia.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

@Service
public class AvailabilityService {

    private static final LocalTime OPEN = LocalTime.of(10, 0);
    private static final LocalTime CLOSE = LocalTime.of(19, 0);

    private static final int BLOCK_MINUTES = 40;

    private final AppointmentRepository appointmentRepo;

    public AvailabilityService(AppointmentRepository appointmentRepo) {
        this.appointmentRepo = appointmentRepo;
    }

    public AvailabilityResponse getAvailability(Long barberId, LocalDateTime day, int stepMinutes) {
        LocalDateTime from = day.toLocalDate().atTime(OPEN);
        LocalDateTime to = day.toLocalDate().atTime(CLOSE);

        // Trae las citas que se cruzan con el día (para filtrar)
        var appts = appointmentRepo.findOverlapping(barberId, from, to);

        var available = new ArrayList<LocalDateTime>();

        // Solo ofrezco inicios donde quepa el bloqueo completo
        LocalDateTime lastPossibleStart = to.minusMinutes(BLOCK_MINUTES);

        for (LocalDateTime t = from; !t.isAfter(lastPossibleStart); t = t.plusMinutes(stepMinutes)) {
            LocalDateTime slotStart = t;
            LocalDateTime slotEnd = t.plusMinutes(BLOCK_MINUTES);

            boolean overlaps = appts.stream().anyMatch(a ->
                    a.getStartAt().isBefore(slotEnd) && a.getEndAt().isAfter(slotStart)
            );

            if (!overlaps) available.add(slotStart);
        }

        // En la respuesta sigo usando el campo slotMinutes como "duración/bloqueo" (40),
        // para no cambiar tu DTO por ahora.
        return new AvailabilityResponse(barberId, from, to, BLOCK_MINUTES, available);
    }
}
