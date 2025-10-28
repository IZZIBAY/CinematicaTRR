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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";
    
    @GetMapping
    public String profilePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        model.addAttribute("user", user);
        return "profile/view";
    }
    
    @GetMapping("/edit")
    public String editProfilePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        model.addAttribute("user", user);
        return "profile/edit";
    }
    
    @PostMapping("/edit")
    public String updateProfile(@Valid @ModelAttribute User user, BindingResult result, 
                               @RequestParam(value = "profileImage", required = false) MultipartFile file,
                               @RequestParam(value = "newPassword", required = false) String newPassword,
                               @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                               @RequestParam(value = "currentPassword", required = false) String currentPassword,
                               Model model) {
        if (result.hasErrors()) {
            return "profile/edit";
        }
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();
        
        // Обновляем только разрешенные поля
        currentUser.setFirstName(user.getFirstName());
        currentUser.setLastName(user.getLastName());
        currentUser.setPhoneNumber(user.getPhoneNumber());
        
        // Обработка загрузки изображения
        if (file != null && !file.isEmpty()) {
            try {
                String fileName = saveProfileImage(file);
                currentUser.setProfileImage(fileName);
            } catch (IOException e) {
                System.err.println("Ошибка загрузки изображения: " + e.getMessage());
            }
        }
        
        // Обработка смены пароля (только если указан новый пароль)
        if (newPassword != null && !newPassword.isEmpty()) {
            if (currentPassword == null || currentPassword.isEmpty()) {
                model.addAttribute("error", "Для смены пароля необходимо ввести текущий пароль");
                model.addAttribute("user", currentUser);
                return "profile/edit";
            }
            
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "Новые пароли не совпадают");
                model.addAttribute("user", currentUser);
                return "profile/edit";
            }
            
            try {
                userService.changePassword(currentUser, currentPassword, newPassword);
            } catch (RuntimeException e) {
                model.addAttribute("error", e.getMessage());
                model.addAttribute("user", currentUser);
                return "profile/edit";
            }
        }
        
        userService.updateProfile(currentUser);
        return "redirect:/profile?success=true";
    }
    
    private String saveProfileImage(MultipartFile file) throws IOException {
        // Создаем директорию если не существует
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Генерируем уникальное имя файла
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + fileExtension;
        
        // Сохраняем файл
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);
        
        return "/uploads/" + fileName;
    }
}

