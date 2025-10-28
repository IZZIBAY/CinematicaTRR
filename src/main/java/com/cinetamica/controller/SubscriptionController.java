package com.cinetamica.controller;

import com.cinetamica.model.SubscriptionType;
import com.cinetamica.model.User;
import com.cinetamica.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/subscription")
public class SubscriptionController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public String subscriptionPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            User user = (User) auth.getPrincipal();
            model.addAttribute("user", user);
            model.addAttribute("currentSubscription", user.getSubscriptionType());
        } else {
            model.addAttribute("currentSubscription", SubscriptionType.GUEST);
        }
        
        return "subscription/plans";
    }
    
    @PostMapping("/upgrade")
    public String upgradeToPremium(RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему для покупки подписки");
            return "redirect:/auth/login";
        }
        
        User user = (User) auth.getPrincipal();
        
        // Устанавливаем Premium подписку на 30 дней
        user.setSubscriptionType(SubscriptionType.PREMIUM);
        user.setSubscriptionExpiresAt(LocalDateTime.now().plusDays(30));
        
        userService.updateProfile(user);
        
        redirectAttributes.addFlashAttribute("success", 
            "🎉 Поздравляем! Вы успешно активировали Premium подписку на 30 дней!");
        
        return "redirect:/subscription?success=true";
    }
}

