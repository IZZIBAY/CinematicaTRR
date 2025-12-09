package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.model.User;
import com.cinetamica.service.FavoriteService;
import com.cinetamica.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping
    public String favoritesPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            return "redirect:/auth/login";
        }
        
        User user = (User) auth.getPrincipal();
        var favorites = favoriteService.getUserFavorites(user);
        
        model.addAttribute("favorites", favorites);
        return "favorites/list";
    }
    
    @PostMapping("/toggle/{movieId}")
    @ResponseBody
    public Map<String, Object> toggleFavorite(@PathVariable Long movieId) {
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
        
        boolean isFavorite = favoriteService.toggleFavorite(user, movie);
        
        response.put("success", true);
        response.put("isFavorite", isFavorite);
        response.put("message", isFavorite ? "Добавлено в избранное" : "Удалено из избранного");
        
        return response;
    }
    
    @DeleteMapping("/{movieId}")
    @ResponseBody
    public Map<String, Object> removeFavorite(@PathVariable Long movieId) {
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
        
        favoriteService.removeFromFavorites(user, movie);
        
        response.put("success", true);
        response.put("message", "Удалено из избранного");
        
        return response;
    }
}













