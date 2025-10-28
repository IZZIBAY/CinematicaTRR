package com.cinetamica.repository;

import com.cinetamica.model.Booking;
import com.cinetamica.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByShowtimeId(Long showtimeId);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByBookingDateBetween(LocalDateTime start, LocalDateTime end);
    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);
    List<Booking> findByExpiryDateBefore(LocalDateTime dateTime);
}

