package com.juan.barberia.controller;

import com.juan.barberia.dto.barber.BarberCreateRequest;
import com.juan.barberia.dto.barber.BarberResponse;
import com.juan.barberia.service.BarberService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/barbers")
public class BarberController {

    private final BarberService service;

    public BarberController(BarberService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BarberResponse> create(@Valid @RequestBody BarberCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @GetMapping
    public ResponseEntity<List<BarberResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }
}
