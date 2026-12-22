package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.Booking;
import me.jvdz.fairder.api.entities.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByWorkerIdOrderByBookedAtDesc(Long workerId);

    List<Booking> findByShiftIdOrderByBookedAtDesc(Long shiftId);

    long countByWorkerIdAndStatus(Long workerId, BookingStatus status);
}
