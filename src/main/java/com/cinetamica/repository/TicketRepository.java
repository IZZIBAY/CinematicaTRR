package com.cinetamica.repository;

import com.cinetamica.model.Ticket;
import com.cinetamica.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserId(Long userId);
    List<Ticket> findByShowtimeId(Long showtimeId);
    List<Ticket> findByStatus(TicketStatus status);
    List<Ticket> findByPurchaseDateBetween(LocalDateTime start, LocalDateTime end);
    List<Ticket> findByUserIdAndStatus(Long userId, TicketStatus status);
}

