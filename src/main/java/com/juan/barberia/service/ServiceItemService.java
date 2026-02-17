package com.juan.barberia.service;

import com.juan.barberia.domain.service.ServiceItem;
import com.juan.barberia.dto.service.*;
import com.juan.barberia.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceItemService {

    private final ServiceItemRepository repo;

    public ServiceItemService(ServiceItemRepository repo) {
        this.repo = repo;
    }

    public ServiceItemResponse create(ServiceItemCreateRequest req) {
        ServiceItem s = new ServiceItem();
        s.setName(req.name().trim());
        s.setDurationMinutes(req.durationMinutes());
        s.setActive(true);
        s = repo.save(s);

        return toResponse(s);
    }

    public List<ServiceItemResponse> findAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    private ServiceItemResponse toResponse(ServiceItem s) {
        return new ServiceItemResponse(s.getId(), s.getName(), s.getDurationMinutes(), s.getActive());
    }
}
