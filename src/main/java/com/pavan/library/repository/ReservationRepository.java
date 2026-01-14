package com.pavan.library.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.pavan.library.entity.Reservation;
import com.pavan.library.entity.Users;

public interface ReservationRepository extends JpaRepository<Reservation,Integer> {
    List<Reservation> findByUsers(Users users);
}
