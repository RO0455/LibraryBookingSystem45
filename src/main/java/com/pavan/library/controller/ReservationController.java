package com.pavan.library.controller;

import com.pavan.library.entity.Reservation;
import com.pavan.library.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // ✅ CREATE RESERVATION (JWT USER)
    @PostMapping
    public ResponseEntity<Reservation> create(@RequestBody Reservation reservation) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // 🔐 FROM JWT

        Reservation saved = reservationService.createReservation(email, reservation);
        return ResponseEntity.ok(saved);
    }

    // ✅ GET MY RESERVATIONS
    @GetMapping("/my")
    public ResponseEntity<List<Reservation>> myReservations() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(reservationService.getMyReservations(email));
    }

    // 👮 ADMIN – ALL RESERVATIONS
    @GetMapping
    public ResponseEntity<List<Reservation>> all() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    // 🔁 RETURN BOOK
    @PutMapping("/{id}")
    public ResponseEntity<Reservation> update(
            @PathVariable int id,
            @RequestBody Reservation reservation) {

        return ResponseEntity.ok(
                reservationService.updateReservation(id, reservation)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }
}
