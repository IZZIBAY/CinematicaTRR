package com.cinetamica.repository;

import com.cinetamica.model.Movie;
import com.cinetamica.model.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatus(MovieStatus status);
    List<Movie> findByGenre(String genre);
    List<Movie> findByTitleContainingIgnoreCase(String title);
    List<Movie> findByReleaseYear(Integer releaseYear);
    List<Movie> findByDirectorContainingIgnoreCase(String director);
    List<Movie> findByCastContainingIgnoreCase(String cast);
    
    @Query("SELECT m FROM Movie m WHERE " +
           "LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(m.director) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(m.cast) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Movie> searchByTitleOrDirectorOrCast(@Param("query") String query);
    
    @Query("SELECT m FROM Movie m WHERE " +
           "(:genre IS NULL OR m.genre = :genre) AND " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:year IS NULL OR m.releaseYear = :year)")
    List<Movie> findByFilters(@Param("genre") String genre, 
                              @Param("status") MovieStatus status,
                              @Param("year") Integer year);
    
    List<Movie> findByGenreAndStatus(String genre, MovieStatus status);
}

