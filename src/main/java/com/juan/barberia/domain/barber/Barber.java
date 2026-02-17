package com.juan.barberia.domain.barber;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "barbers")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Barber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false)
    private Boolean active = true;
}
