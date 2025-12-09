package com.cinetamica.service;

import com.cinetamica.model.Movie;
import com.cinetamica.model.Ticket;
import com.cinetamica.model.User;
import com.cinetamica.repository.MovieRepository;
import com.cinetamica.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    public List<Movie> getRecommendations(User user) {
        // Получаем фильмы, на которые пользователь купил билеты
        List<Ticket> userTickets = ticketRepository.findByUserId(user.getId());
        
        if (userTickets.isEmpty()) {
            // Если нет истории покупок, возвращаем популярные фильмы
            return getPopularMovies();
        }
        
        // Получаем жанры просмотренных фильмов
        Map<String, Long> genreCounts = userTickets.stream()
                .map(ticket -> ticket.getShowtime().getMovie().getGenre())
                .collect(Collectors.groupingBy(
                    genre -> genre,
                    Collectors.counting()
                ));
        
        // Находим самый популярный жанр
        String favoriteGenre = genreCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Фантастика");
        
        // Возвращаем фильмы того же жанра, которые пользователь еще не смотрел
        Set<Long> watchedMovieIds = userTickets.stream()
                .map(ticket -> ticket.getShowtime().getMovie().getId())
                .collect(Collectors.toSet());
        
        return movieRepository.findByGenre(favoriteGenre).stream()
                .filter(movie -> !watchedMovieIds.contains(movie.getId()))
                .filter(movie -> movie.getStatus().name().equals("NOW_SHOWING"))
                .sorted((m1, m2) -> Double.compare(
                    m2.getAverageRating(),
                    m1.getAverageRating()
                ))
                .limit(6)
                .collect(Collectors.toList());
    }
    
    private List<Movie> getPopularMovies() {
        // Возвращаем популярные фильмы на основе рейтинга и количества отзывов
        return movieRepository.findAll().stream()
                .filter(movie -> movie.getStatus().name().equals("NOW_SHOWING"))
                .sorted((m1, m2) -> {
                    // Сортируем по рейтингу и количеству отзывов
                    int ratingCompare = Double.compare(
                        m2.getAverageRating(),
                        m1.getAverageRating()
                    );
                    if (ratingCompare != 0) {
                        return ratingCompare;
                    }
                    return Integer.compare(
                        m2.getReviewCount(),
                        m1.getReviewCount()
                    );
                })
                .limit(6)
                .collect(Collectors.toList());
    }
    
    public List<Movie> getSimilarMovies(Movie movie, int limit) {
        return movieRepository.findByGenre(movie.getGenre()).stream()
                .filter(m -> !m.getId().equals(movie.getId()))
                .sorted((m1, m2) -> Double.compare(
                    m2.getAverageRating(),
                    m1.getAverageRating()
                ))
                .limit(limit)
                .collect(Collectors.toList());
    }
}













