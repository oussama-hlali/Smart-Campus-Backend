package com.smartcampus.campus.repository;

import com.smartcampus.campus.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
