package com.juan.barberia.service;

import com.juan.barberia.domain.appointment.Appointment;
import com.juan.barberia.domain.user.User;
import com.juan.barberia.dto.appointment.*;
import com.juan.barberia.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private static final LocalTime OPEN = LocalTime.of(10, 0);
    private static final LocalTime CLOSE = LocalTime.of(19, 0);

    private static final int BLOCK_MINUTES = 40;

    private final AppointmentRepository appointmentRepo;
    private final BarberRepository barberRepo;
    private final ServiceItemRepository serviceRepo;
    private final UserRepository userRepo;

    public AppointmentService(AppointmentRepository appointmentRepo,
                              BarberRepository barberRepo,
                              ServiceItemRepository serviceRepo,
                              UserRepository userRepo) {
        this.appointmentRepo = appointmentRepo;
        this.barberRepo = barberRepo;
        this.serviceRepo = serviceRepo;
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> list(Long barberId, LocalDateTime from, LocalDateTime to) {
        return appointmentRepo.findByBarberIdAndStartAtBetween(barberId, from, to)
                .stream()
                .map(a -> new AppointmentResponse(
                        a.getId(),
                        a.getBarber().getId(),
                        a.getService().getId(),
                        a.getStartAt(),
                    a.getEndAt(),
                    a.getUser().getName()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listMyUpcoming() {
        User user = requireCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        return appointmentRepo.findByUserIdAndStartAtAfterOrderByStartAtAsc(user.getId(), now)
                .stream()
                .map(a -> new AppointmentResponse(
                        a.getId(),
                        a.getBarber().getId(),
                        a.getService().getId(),
                        a.getStartAt(),
                    a.getEndAt(),
                    a.getUser().getName()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listUpcomingAll() {
        LocalDateTime now = LocalDateTime.now();

        return appointmentRepo.findByStartAtAfterOrderByStartAtAsc(now)
                .stream()
                .map(a -> new AppointmentResponse(
                        a.getId(),
                        a.getBarber().getId(),
                        a.getService().getId(),
                        a.getStartAt(),
                    a.getEndAt(),
                    a.getUser().getName()
                ))
                .toList();
    }

    public void cancel(Long id) {
        appointmentRepo.deleteById(id);
    }

    public void cancelForCurrentUser(Long id) {
        User user = requireCurrentUser();
        Appointment appointment = appointmentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        if (!appointment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }

        appointmentRepo.delete(appointment);
    }

    @Transactional
    public AppointmentResponse create(AppointmentCreateRequest req) {
        User user = requireCurrentUser();

        // Día de la cita que se quiere crear
        LocalDateTime start = req.startAt();
        LocalDate day = start.toLocalDate();

        // Regla negocio: 1 cita por día y usuario
        if (appointmentRepo.existsForUserOnDay(user.getId(), day)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya tienes una cita para ese día. Cancela la anterior o entra con otro usuario."
            );
        }

        var barber = barberRepo.findById(req.barberId())
                .orElseThrow(() -> new IllegalArgumentException("Barber not found"));

        var service = serviceRepo.findById(req.serviceId())
                .orElseThrow(() -> new IllegalArgumentException("Service not found"));

        LocalDateTime end = start.plusMinutes(BLOCK_MINUTES);

        validateWorkingHours(start, end);

        if (appointmentRepo.existsOverlap(barber.getId(), start, end)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Barber already booked in that time");
        }

        Appointment a = new Appointment();
        a.setUser(user);
        a.setBarber(barber);
        a.setService(service);
        a.setStartAt(start);
        a.setEndAt(end);

        a = appointmentRepo.save(a);

        return new AppointmentResponse(
                a.getId(),
                barber.getId(),
                service.getId(),
                a.getStartAt(),
            a.getEndAt(),
            a.getUser().getName()
        );
    }

    private void validateWorkingHours(LocalDateTime start, LocalDateTime end) {
        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();

        if (startTime.isBefore(OPEN) || endTime.isAfter(CLOSE)) {
            throw new IllegalArgumentException("Outside working hours (10:00-19:00)");
        }
    }

    private User requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = (auth != null ? auth.getName() : null);

        if (email == null || email.isBlank() || "anonymousUser".equals(email)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
