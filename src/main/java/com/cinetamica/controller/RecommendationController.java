package com.cinetamica.controller;

import com.cinetamica.model.User;
import com.cinetamica.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecommendationController {
    
    @Autowired
    private RecommendationService recommendationService;
    
    @GetMapping("/recommendations")
    public String recommendationsPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            return "redirect:/auth/login";
        }
        
        User user = (User) auth.getPrincipal();
        var recommendations = recommendationService.getRecommendations(user);
        
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("title", "Рекомендации для вас");
        
        return "movies/recommendations";
    }
}













