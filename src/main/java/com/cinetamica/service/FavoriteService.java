package com.cinetamica.service;

import com.cinetamica.model.Favorite;
import com.cinetamica.model.Movie;
import com.cinetamica.model.User;
import com.cinetamica.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    public boolean addToFavorites(User user, Movie movie) {
        if (favoriteRepository.existsByUserAndMovie(user, movie)) {
            return false; // Уже в избранном
        }
        Favorite favorite = new Favorite(user, movie);
        favoriteRepository.save(favorite);
        return true;
    }
    
    public boolean removeFromFavorites(User user, Movie movie) {
        if (!favoriteRepository.existsByUserAndMovie(user, movie)) {
            return false; // Не в избранном
        }
        favoriteRepository.deleteByUserAndMovie(user, movie);
        return true;
    }
    
    public boolean toggleFavorite(User user, Movie movie) {
        if (favoriteRepository.existsByUserAndMovie(user, movie)) {
            removeFromFavorites(user, movie);
            return false;
        } else {
            addToFavorites(user, movie);
            return true;
        }
    }
    
    public boolean isFavorite(User user, Movie movie) {
        return favoriteRepository.existsByUserAndMovie(user, movie);
    }
    
    public List<Movie> getUserFavorites(User user) {
        return favoriteRepository.findByUser(user)
                .stream()
                .map(Favorite::getMovie)
                .collect(Collectors.toList());
    }
    
    public long getFavoriteCount(Movie movie) {
        // Для подсчета количества избранного можно использовать запрос
        return favoriteRepository.findAll()
                .stream()
                .filter(f -> f.getMovie().getId().equals(movie.getId()))
                .count();
    }
}













