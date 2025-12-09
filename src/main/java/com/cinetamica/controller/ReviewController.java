package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.model.Review;
import com.cinetamica.model.User;
import com.cinetamica.service.MovieService;
import com.cinetamica.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/reviews")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private MovieService movieService;
    
    @PostMapping("/add/{movieId}")
    @ResponseBody
    public Map<String, Object> addReview(@PathVariable Long movieId,
                                         @RequestParam Integer rating,
                                         @RequestParam(required = false) String comment) {
        Map<String, Object> response = new HashMap<>();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            response.put("success", false);
            response.put("message", "Необходимо войти в систему");
            return response;
        }
        
        User user = (User) auth.getPrincipal();
        Movie movie = movieService.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Фильм не найден"));
        
        if (rating < 1 || rating > 5) {
            response.put("success", false);
            response.put("message", "Рейтинг должен быть от 1 до 5");
            return response;
        }
        
        Review review = reviewService.addReview(user, movie, rating, comment);
        
        response.put("success", true);
        response.put("message", "Отзыв добавлен");
        response.put("review", Map.of(
            "id", review.getId(),
            "rating", review.getRating(),
            "comment", review.getComment() != null ? review.getComment() : "",
            "userName", user.getUsername(),
            "createdAt", review.getCreatedAt().toString()
        ));
        
        return response;
    }
    
    @DeleteMapping("/{reviewId}")
    @ResponseBody
    public Map<String, Object> deleteReview(@PathVariable Long reviewId) {
        Map<String, Object> response = new HashMap<>();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            response.put("success", false);
            response.put("message", "Необходимо войти в систему");
            return response;
        }
        
        User user = (User) auth.getPrincipal();
        reviewService.deleteReview(reviewId, user);
        
        response.put("success", true);
        response.put("message", "Отзыв удален");
        
        return response;
    }
}

