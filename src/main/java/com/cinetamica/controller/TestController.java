package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class TestController {
    
    @Autowired
    private MovieService movieService;
    
    @GetMapping("/test")
    public String testPage(Model model) {
        List<Movie> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        model.addAttribute("count", movies.size());
        return "test";
    }
}

