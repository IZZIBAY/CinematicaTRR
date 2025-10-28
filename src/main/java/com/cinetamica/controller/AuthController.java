package com.cinetamica.controller;

import com.cinetamica.model.User;
import com.cinetamica.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }
    
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String registerUser(@Valid User user, BindingResult result, String confirmPassword, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        
        // Проверка совпадения паролей
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Пароли не совпадают");
            return "auth/register";
        }
        
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Пользователь с таким именем уже существует");
            return "auth/register";
        }
        
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Пользователь с таким email уже существует");
            return "auth/register";
        }
        
        userService.saveUser(user);
        model.addAttribute("success", "Регистрация прошла успешно! Теперь вы можете войти в систему.");
        return "auth/login";
    }
}
