package com.juan.barberia.repository;

import com.juan.barberia.domain.appointment.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
      select (count(a) > 0) from Appointment a
      where a.barber.id = :barberId
        and a.startAt < :end
        and a.endAt > :start
    """)
    boolean existsOverlap(
            @Param("barberId") Long barberId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
      select a from Appointment a
      where a.barber.id = :barberId
        and a.startAt < :to
        and a.endAt > :from
    """)
    List<Appointment> findOverlapping(
            @Param("barberId") Long barberId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
      select a from Appointment a
      where a.barber.id = :barberId
        and a.startAt between :from and :to
      order by a.startAt asc
    """)
    List<Appointment> findByBarberIdAndStartAtBetween(
            @Param("barberId") Long barberId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

        List<Appointment> findByUserIdAndStartAtAfterOrderByStartAtAsc(
          Long userId,
          LocalDateTime from
        );

        List<Appointment> findByStartAtAfterOrderByStartAtAsc(LocalDateTime from);

    // NUEVO: un usuario solo puede tener una cita en ese día
    @Query("""
      select (count(a) > 0) from Appointment a
      where a.user.id = :userId
        and function('date', a.startAt) = :day
    """)
    boolean existsForUserOnDay(
            @Param("userId") Long userId,
            @Param("day") LocalDate day
    );
}
