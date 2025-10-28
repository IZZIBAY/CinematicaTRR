package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping("/movies")
    public List<Movie> getAllMovies() {
        return movieService.getAllMovies();
    }
    
    @GetMapping("/movies/count")
    public String getMoviesCount() {
        return "Movies count: " + movieService.getAllMovies().size();
    }
}

