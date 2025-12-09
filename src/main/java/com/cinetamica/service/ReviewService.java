package com.cinetamica.service;

import com.cinetamica.model.Movie;
import com.cinetamica.model.Review;
import com.cinetamica.model.User;
import com.cinetamica.repository.MovieRepository;
import com.cinetamica.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private MovieRepository movieRepository;
    
    public Review addReview(User user, Movie movie, Integer rating, String comment) {
        // Проверяем, существует ли уже отзыв от этого пользователя
        Optional<Review> existingReview = reviewRepository.findByUserAndMovie(user, movie);
        
        Review review;
        if (existingReview.isPresent()) {
            // Обновляем существующий отзыв
            review = existingReview.get();
            review.setRating(rating);
            review.setComment(comment);
        } else {
            // Создаем новый отзыв
            review = new Review(user, movie, rating, comment);
        }
        
        review = reviewRepository.save(review);
        
        // Обновляем средний рейтинг фильма
        updateMovieRating(movie);
        
        return review;
    }
    
    public void deleteReview(Long reviewId, User user) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isPresent()) {
            Review review = reviewOpt.get();
            // Проверяем, что отзыв принадлежит пользователю или пользователь - админ
            if (review.getUser().getId().equals(user.getId()) || user.getRole().name().equals("ADMIN")) {
                Movie movie = review.getMovie();
                reviewRepository.delete(review);
                updateMovieRating(movie);
            }
        }
    }
    
    public List<Review> getMovieReviews(Movie movie) {
        List<Review> reviews = reviewRepository.findByMovie(movie);
        // Инициализируем ленивые связи (user) внутри транзакции
        if (reviews != null) {
            for (Review r : reviews) {
                try {
                    if (r != null && r.getUser() != null) {
                        r.getUser().getUsername();
                    }
                } catch (Exception ignored) {}
            }
        }
        return reviews;
    }
    
    public List<Review> getUserReviews(User user) {
        return reviewRepository.findByUser(user);
    }
    
    public Optional<Review> getUserReviewForMovie(User user, Movie movie) {
        return reviewRepository.findByUserAndMovie(user, movie);
    }
    
    private void updateMovieRating(Movie movie) {
        List<Review> reviews = reviewRepository.findByMovie(movie);
        movie.updateAverageRating(reviews);
        movieRepository.save(movie);
    }
    
    public double getAverageRating(Movie movie) {
        List<Review> reviews = reviewRepository.findByMovie(movie);
        if (reviews.isEmpty()) {
            return 0.0;
        }
        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }
}


