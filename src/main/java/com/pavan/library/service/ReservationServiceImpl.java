package com.pavan.library.service;

import com.pavan.library.entity.Books;
import com.pavan.library.entity.Reservation;
import com.pavan.library.entity.Users;
import com.pavan.library.repository.BooksRepository;
import com.pavan.library.repository.ReservationRepository;
import com.pavan.library.repository.UsersRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private BooksRepository booksRepository;

    /* =========================================================
       📌 CREATE RESERVATION (JWT USER)
       ========================================================= */

    @Override
    public Reservation createReservation(String email, Reservation req) {

        // 🔐 USER FROM JWT (NOT FROM REQUEST BODY)
        Users user = usersRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        // 📘 BOOK VALIDATION
        if (req.getBooks() == null || req.getBooks().getId() <= 0) {
            throw new IllegalArgumentException("Book ID is required");
        }

        Books book = booksRepository.findById(req.getBooks().getId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available");
        }

        // 🚫 PREVENT DUPLICATE ACTIVE RESERVATION
        boolean alreadyReserved = reservationRepository
                .findByUsers(user)
                .stream()
                .anyMatch(r ->
                        r.getBooks().getId() == book.getId()
                        && "ACTIVE".equalsIgnoreCase(r.getStatus())
                );

        if (alreadyReserved) {
            throw new IllegalStateException("You already reserved this book");
        }

        // 📅 DATE VALIDATION
        if (req.getIssue_date() == null || req.getReturn_date() == null) {
            throw new IllegalArgumentException("Issue date and return date are required");
        }

        if (req.getReturn_date().isBefore(req.getIssue_date())) {
            throw new IllegalArgumentException("Return date cannot be before issue date");
        }

        // 🔒 LOCK BOOK
        book.setAvailable(false);
        booksRepository.save(book);

        // 💾 SAVE RESERVATION
        req.setUsers(user);        // ✅ SET FROM JWT
        req.setBooks(book);
        req.setStatus("ACTIVE");

        return reservationRepository.save(req);
    }

    /* =========================================================
       📌 GET LOGGED-IN USER RESERVATIONS
       ========================================================= */

    @Override
    public List<Reservation> getMyReservations(String email) {

        Users user = usersRepository.findByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        return reservationRepository.findByUsers(user);
    }

    /* =========================================================
       📌 ADMIN – GET ALL RESERVATIONS
       ========================================================= */

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    /* =========================================================
       📌 UPDATE RESERVATION (RETURN BOOK)
       ========================================================= */

    @Override
    public Reservation updateReservation(int id, Reservation updated) {

        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

        // 🔁 RETURN BOOK
        if ("RETURNED".equalsIgnoreCase(updated.getStatus())
                && !"RETURNED".equalsIgnoreCase(existing.getStatus())) {

            Books book = existing.getBooks();
            book.setAvailable(true);
            booksRepository.save(book);

            existing.setStatus("RETURNED");
        }

        return reservationRepository.save(existing);
    }

    /* =========================================================
       📌 DELETE RESERVATION
       ========================================================= */

    @Override
    public void deleteReservation(int id) {

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

        // 🔓 RESTORE BOOK IF ACTIVE
        if ("ACTIVE".equalsIgnoreCase(reservation.getStatus())) {
            Books book = reservation.getBooks();
            book.setAvailable(true);
            booksRepository.save(book);
        }

        reservationRepository.delete(reservation);
    }
}
