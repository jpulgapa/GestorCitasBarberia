package com.juan.barberia.domain.appointment;

import com.juan.barberia.domain.barber.Barber;
import com.juan.barberia.domain.service.ServiceItem;
import com.juan.barberia.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Barber barber;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ServiceItem service;

    // NUEVO: quién reservó
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime endAt;
}
