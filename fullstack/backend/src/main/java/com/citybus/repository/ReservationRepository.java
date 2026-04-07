package com.citybus.repository;

import com.citybus.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("SELECT r FROM Reservation r WHERE r.startTime BETWEEN :start AND :end")
    List<Reservation> findStartingBetween(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);
}
