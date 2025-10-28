package com.cinetamica.repository;

import com.cinetamica.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    List<Showtime> findByMovieId(Long movieId);
    List<Showtime> findByStartTimeAfter(LocalDateTime dateTime);
    List<Showtime> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Showtime> findByHallNumber(Integer hallNumber);
}

