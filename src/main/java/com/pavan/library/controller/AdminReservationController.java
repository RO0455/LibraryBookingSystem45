package com.pavan.library.controller;

import com.pavan.library.entity.Books;
import com.pavan.library.entity.Reservation;
import com.pavan.library.repository.BooksRepository;
import com.pavan.library.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reservations")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReservationController {

    private final ReservationRepository reservationRepository;
    private final BooksRepository booksRepository;

    public AdminReservationController(
            ReservationRepository reservationRepository,
            BooksRepository booksRepository) {
        this.reservationRepository = reservationRepository;
        this.booksRepository = booksRepository;
    }

    // 📋 Get all reservations
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // 🔁 Return book
    @PutMapping("/{id}/return")
    @Transactional
    public void returnBook(@PathVariable int id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        if ("RETURNED".equals(reservation.getStatus())) {
            return;
        }

        Books book = reservation.getBooks();

        reservation.setStatus("RETURNED");
        reservation.setReturn_date(LocalDate.now());

        book.setAvailable(true);

        reservationRepository.save(reservation);
        booksRepository.save(book);
    }
}
