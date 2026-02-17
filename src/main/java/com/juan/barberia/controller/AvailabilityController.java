package com.juan.barberia.controller;



import com.juan.barberia.dto.availability.AvailabilityResponse;
import com.juan.barberia.service.AvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

import static org.springframework.format.annotation.DateTimeFormat.ISO;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<AvailabilityResponse> get(
            @RequestParam Long barberId,
            @RequestParam @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime day,
            @RequestParam(defaultValue = "5") int stepMinutes
    ) {
        return ResponseEntity.ok(service.getAvailability(barberId, day, stepMinutes));
    }
}
