package com.juan.barberia.controller;

import com.juan.barberia.dto.appointment.AppointmentCreateRequest;
import com.juan.barberia.dto.appointment.AppointmentResponse;
import com.juan.barberia.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> list(
            @RequestParam Long barberId,
            @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(service.list(barberId, from, to));
    }

    @GetMapping("/my")
    public ResponseEntity<List<AppointmentResponse>> listMine() {
        return ResponseEntity.ok(service.listMyUpcoming());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<List<AppointmentResponse>> listPendingAll() {
        return ResponseEntity.ok(service.listUpcomingAll());
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentCreateRequest req) {
        var res = service.create(req);
        return ResponseEntity.status(201).body(res);
    }

    @DeleteMapping("/my/{id}")
    public ResponseEntity<Void> cancelMine(@PathVariable Long id) {
        service.cancelForCurrentUser(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }

}

