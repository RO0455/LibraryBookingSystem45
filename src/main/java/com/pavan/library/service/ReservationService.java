package com.pavan.library.service;

import java.util.List;

import com.pavan.library.entity.Reservation;

public interface ReservationService {

    /**
     * 🔐 Create reservation for logged-in user
     * User is derived from JWT (email)
     */
    Reservation createReservation(String email, Reservation reservation);

    /**
     * 📌 Get reservations of logged-in user
     */
    List<Reservation> getMyReservations(String email);

    /**
     * 👮 Admin: Get all reservations
     */
    List<Reservation> getAllReservations();

    /**
     * 🔁 Update reservation (Return book)
     */
    Reservation updateReservation(int id, Reservation updatedReservation);

    /**
     * 🗑 Delete reservation
     */
    void deleteReservation(int id);
}
