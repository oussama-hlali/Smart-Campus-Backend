package com.smartcampus.campus.controller;

import com.smartcampus.campus.entity.Reservation;
import com.smartcampus.campus.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<Reservation> getAll() {
        return reservationService.findAll();
    }

    /**
     * Crée une réservation. Le nom de l'étudiant est lu dans le token Keycloak.
     * Body : { "roomId": 1, "date": "2026-12-01", "purpose": "Révision" }
     */
    @PostMapping
    public ResponseEntity<Reservation> create(@RequestBody Reservation reservation,
                                              @AuthenticationPrincipal Jwt jwt) {
        reservation.setStudentName(jwt.getClaimAsString("preferred_username"));
        Reservation saved = reservationService.create(reservation);
        if (saved == null) {
            return ResponseEntity.badRequest().build(); // salle introuvable
        }
        return ResponseEntity.ok(saved);
    }
}
