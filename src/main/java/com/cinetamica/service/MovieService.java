package com.cinetamica.service;

import com.cinetamica.model.Movie;
import com.cinetamica.model.MovieStatus;
import com.cinetamica.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MovieService {
    
    @Autowired
    private MovieRepository movieRepository;
    
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
    
    public Optional<Movie> findById(Long id) {
        return movieRepository.findById(id);
    }
    
    public List<Movie> findByStatus(MovieStatus status) {
        return movieRepository.findByStatus(status);
    }
    
    public List<Movie> findByGenre(String genre) {
        return movieRepository.findByGenre(genre);
    }
    
    public List<Movie> searchByTitle(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }
    
    public List<Movie> findByReleaseYear(Integer year) {
        return movieRepository.findByReleaseYear(year);
    }
    
    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }
    
    public Movie updateMovie(Movie movie) {
        return movieRepository.save(movie);
    }
    
    public void deleteMovie(Long id) {
        movieRepository.deleteById(id);
    }
    
    public List<Movie> getNowShowingMovies() {
        return movieRepository.findByStatus(MovieStatus.NOW_SHOWING);
    }
    
    public List<Movie> getComingSoonMovies() {
        return movieRepository.findByStatus(MovieStatus.COMING_SOON);
    }
    
    public List<Movie> searchMovies(String query) {
        return movieRepository.searchByTitleOrDirectorOrCast(query);
    }
    
    public List<Movie> findByFilters(String genre, String status, Integer year) {
        MovieStatus movieStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                movieStatus = MovieStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Если статус неверный, игнорируем его
            }
        }
        return movieRepository.findByFilters(genre, movieStatus, year);
    }
    
    public List<Movie> findByDirector(String director) {
        return movieRepository.findByDirectorContainingIgnoreCase(director);
    }
    
    public List<Movie> findByCast(String cast) {
        return movieRepository.findByCastContainingIgnoreCase(cast);
    }
}

