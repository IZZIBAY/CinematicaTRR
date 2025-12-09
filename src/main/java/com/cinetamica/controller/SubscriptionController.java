package com.cinetamica.controller;

import com.cinetamica.model.SubscriptionType;
import com.cinetamica.model.User;
import com.cinetamica.repository.UserRepository;
import com.cinetamica.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
    
    @Autowired
    private UserRepository userRepository;
    
    private static final double PREMIUM_PRICE = 4990.0;
    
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
    
    @GetMapping("/confirm")
    public String confirmPurchasePage(Model model, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему для покупки подписки");
            return "redirect:/auth/login";
        }
        
        User user = (User) auth.getPrincipal();
        
        // Обновляем пользователя из БД для актуального баланса
        User currentUser = userRepository.findById(user.getId()).orElse(user);
        
        // Проверяем, нет ли уже Premium подписки
        if (currentUser.getSubscriptionType() == SubscriptionType.PREMIUM && currentUser.isPremium()) {
            redirectAttributes.addFlashAttribute("error", "У вас уже активна Premium подписка!");
            return "redirect:/subscription";
        }
        
        model.addAttribute("user", currentUser);
        model.addAttribute("price", PREMIUM_PRICE);
        model.addAttribute("hasEnoughBalance", currentUser.getBalance() >= PREMIUM_PRICE);
        
        return "subscription/confirm";
    }
    
    @PostMapping("/upgrade")
    public String upgradeToPremium(RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            redirectAttributes.addFlashAttribute("error", "Необходимо войти в систему для покупки подписки");
            return "redirect:/auth/login";
        }
        
        User user = (User) auth.getPrincipal();
        User currentUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        
        // Проверяем баланс
        if (currentUser.getBalance() < PREMIUM_PRICE) {
            redirectAttributes.addFlashAttribute("error", 
                "Недостаточно средств на балансе! У вас: " + currentUser.getBalance() + " сом, нужно: " + PREMIUM_PRICE + " сом");
            return "redirect:/subscription/confirm";
        }
        
        // Проверяем, нет ли уже Premium подписки
        if (currentUser.getSubscriptionType() == SubscriptionType.PREMIUM && currentUser.isPremium()) {
            redirectAttributes.addFlashAttribute("error", "У вас уже активна Premium подписка!");
            return "redirect:/subscription";
        }
        
        // Списываем деньги с баланса
        currentUser.deductBalance(PREMIUM_PRICE);
        
        // Устанавливаем Premium подписку на 30 дней
        currentUser.setSubscriptionType(SubscriptionType.PREMIUM);
        currentUser.setSubscriptionExpiresAt(LocalDateTime.now().plusDays(30));
        
        userService.updateProfile(currentUser);
        
        // Обновляем пользователя в сессии
        updateUserInSession(currentUser.getId());
        
        redirectAttributes.addFlashAttribute("success", 
            "🎉 Поздравляем! Вы успешно активировали Premium подписку на 30 дней!");
        
        return "redirect:/subscription?success=true";
    }
    
    private void updateUserInSession(Long userId) {
        User updatedUser = userRepository.findById(userId).orElse(null);
        if (updatedUser != null) {
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                updatedUser, 
                updatedUser.getPassword(), 
                updatedUser.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
    }
}


