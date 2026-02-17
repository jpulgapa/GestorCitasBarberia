package com.juan.barberia.service;

import com.juan.barberia.domain.barber.Barber;
import com.juan.barberia.dto.barber.*;
import com.juan.barberia.repository.BarberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BarberService {

    private final BarberRepository repo;

    public BarberService(BarberRepository repo) {
        this.repo = repo;
    }

    public BarberResponse create(BarberCreateRequest req) {
        Barber b = new Barber();
        b.setName(req.name().trim());
        b.setActive(true);
        b = repo.save(b);
        return toResponse(b);
    }

    public List<BarberResponse> findAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    private BarberResponse toResponse(Barber b) {
        return new BarberResponse(b.getId(), b.getName(), b.getActive());
    }
}
