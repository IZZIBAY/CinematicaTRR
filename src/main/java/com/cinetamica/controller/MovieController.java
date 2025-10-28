package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.model.MovieStatus;
import com.cinetamica.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class MovieController {
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping("/")
    public String homePage(Model model, 
                          @RequestParam(defaultValue = "1") int nowShowingPage,
                          @RequestParam(defaultValue = "1") int comingSoonPage) {
        List<Movie> allNowShowing = movieService.getNowShowingMovies();
        List<Movie> allComingSoon = movieService.getComingSoonMovies();
        
        // Пагинация: 6 фильмов на страницу
        int pageSize = 6;
        
        // Для "Сейчас в прокате"
        int nowShowingStart = (nowShowingPage - 1) * pageSize;
        int nowShowingEnd = Math.min(nowShowingStart + pageSize, allNowShowing.size());
        List<Movie> nowShowing = allNowShowing.subList(
            Math.min(nowShowingStart, allNowShowing.size()), 
            nowShowingEnd
        );
        int nowShowingTotalPages = (int) Math.ceil((double) allNowShowing.size() / pageSize);
        
        // Для "Скоро в прокате"
        int comingSoonStart = (comingSoonPage - 1) * pageSize;
        int comingSoonEnd = Math.min(comingSoonStart + pageSize, allComingSoon.size());
        List<Movie> comingSoon = allComingSoon.subList(
            Math.min(comingSoonStart, allComingSoon.size()), 
            comingSoonEnd
        );
        int comingSoonTotalPages = (int) Math.ceil((double) allComingSoon.size() / pageSize);
        
        model.addAttribute("nowShowing", nowShowing);
        model.addAttribute("comingSoon", comingSoon);
        model.addAttribute("nowShowingPage", nowShowingPage);
        model.addAttribute("nowShowingTotalPages", nowShowingTotalPages);
        model.addAttribute("comingSoonPage", comingSoonPage);
        model.addAttribute("comingSoonTotalPages", comingSoonTotalPages);
        
        return "index";
    }
    
    @GetMapping("/movies")
    public String moviesPage(Model model, 
                           @RequestParam(required = false) String genre, 
                           @RequestParam(required = false) String status,
                           @RequestParam(defaultValue = "1") int page) {
        List<Movie> allMovies;
        
        if (genre != null && !genre.isEmpty()) {
            allMovies = movieService.findByGenre(genre);
        } else if (status != null && !status.isEmpty()) {
            allMovies = movieService.findByStatus(MovieStatus.valueOf(status.toUpperCase()));
        } else {
            allMovies = movieService.getAllMovies();
        }
        
        // Пагинация: 9 фильмов на страницу
        int pageSize = 9;
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, allMovies.size());
        List<Movie> movies = allMovies.subList(
            Math.min(start, allMovies.size()), 
            end
        );
        int totalPages = (int) Math.ceil((double) allMovies.size() / pageSize);
        
        model.addAttribute("movies", movies);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("selectedGenre", genre);
        model.addAttribute("selectedStatus", status);
        return "movies/list";
    }
    
    @GetMapping("/movies/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        Movie movie = movieService.findById(id)
                .orElseThrow(() -> new RuntimeException("Фильм не найден"));
        
        // Получаем похожие фильмы (того же жанра, но не текущий фильм)
        List<Movie> similarMovies = movieService.findByGenre(movie.getGenre())
                .stream()
                .filter(m -> !m.getId().equals(id))
                .limit(3)
                .toList();
        
        model.addAttribute("movie", movie);
        model.addAttribute("similarMovies", similarMovies);
        return "movies/details";
    }
    
    @GetMapping("/movies/search")
    public String searchMovies(@RequestParam String query, Model model) {
        List<Movie> movies = movieService.searchByTitle(query);
        model.addAttribute("movies", movies);
        model.addAttribute("query", query);
        return "movies/search";
    }
}

