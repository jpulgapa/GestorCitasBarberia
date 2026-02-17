package com.juan.barberia.repository;

import com.juan.barberia.domain.barber.Barber;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BarberRepository extends JpaRepository<Barber, Long> {
}
