package com.cinetamica.controller;

import com.cinetamica.model.User;
import com.cinetamica.repository.UserRepository;
import com.cinetamica.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping
    public String profilePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User sessionUser = (User) auth.getPrincipal();
        
        // Загружаем актуального пользователя из БД
        User user = userRepository.findById(sessionUser.getId())
                .orElse(sessionUser);
        
        model.addAttribute("user", user);
        return "profile/view";
    }
    
    @GetMapping("/edit")
    public String editProfilePage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User sessionUser = (User) auth.getPrincipal();
        
        // Загружаем актуального пользователя из БД
        User user = userRepository.findById(sessionUser.getId())
                .orElse(sessionUser);
        
        model.addAttribute("user", user);
        return "profile/edit";
    }
    
    @PostMapping("/edit")
    public String updateProfile(@RequestParam(value = "firstName", required = false) String firstName,
                               @RequestParam(value = "lastName", required = false) String lastName,
                               @RequestParam(value = "username", required = false) String username,
                               @RequestParam(value = "email", required = false) String email,
                               @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                               @RequestParam(value = "profileImage", required = false) MultipartFile file,
                               @RequestParam(value = "newPassword", required = false) String newPassword,
                               @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                               Model model) {
        
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User sessionUser = (User) auth.getPrincipal();
            
            // Загружаем актуального пользователя из БД
            User currentUser = userRepository.findById(sessionUser.getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            System.out.println("\n=== НАЧАЛО ОБНОВЛЕНИЯ ПРОФИЛЯ ===");
            System.out.println("Текущий profileImage в БД: " + currentUser.getProfileImage());
            
            // Обновляем только разрешенные поля
            if (firstName != null && !firstName.isEmpty()) {
                currentUser.setFirstName(firstName);
            }
            if (lastName != null && !lastName.isEmpty()) {
                currentUser.setLastName(lastName);
            }
            if (phoneNumber != null) {
                currentUser.setPhoneNumber(phoneNumber);
            }
            if (username != null && !username.isEmpty()) {
                currentUser.setUsername(username);
            }
            if (email != null && !email.isEmpty()) {
                currentUser.setEmail(email);
            }
        
            // Обработка загрузки изображения - ПРИОРИТЕТ
            System.out.println("\n=== ПРОВЕРКА ФАЙЛА ===");
            System.out.println("file == null: " + (file == null));
            if (file != null) {
                System.out.println("file.isEmpty(): " + file.isEmpty());
                System.out.println("file.getSize(): " + file.getSize());
                System.out.println("file.getOriginalFilename(): " + file.getOriginalFilename());
            }
            
            if (file != null && !file.isEmpty() && file.getSize() > 0) {
                try {
                    System.out.println("\n=== ОБРАБОТКА ЗАГРУЗКИ ИЗОБРАЖЕНИЯ ===");
                    System.out.println("Исходное имя файла: " + file.getOriginalFilename());
                    System.out.println("Размер файла: " + file.getSize() + " байт");
                    System.out.println("Тип файла: " + file.getContentType());
                    
                    String newProfileImageUrl = saveProfileImage(file);
                    System.out.println("✓✓✓ Полученный URL: " + newProfileImageUrl);
                    
                    // НЕМЕДЛЕННО устанавливаем путь в пользователя
                    currentUser.setProfileImage(newProfileImageUrl);
                    System.out.println("✓✓✓ Установлен profileImage: " + currentUser.getProfileImage());
                    
                } catch (IOException e) {
                    e.printStackTrace();
                    System.err.println("❌ ОШИБКА загрузки изображения: " + e.getMessage());
                    model.addAttribute("error", "Ошибка при загрузке изображения: " + e.getMessage());
                    model.addAttribute("user", currentUser);
                    return "profile/edit";
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("❌ НЕОЖИДАННАЯ ОШИБКА: " + e.getMessage());
                    model.addAttribute("error", "Ошибка: " + e.getMessage());
                    model.addAttribute("user", currentUser);
                    return "profile/edit";
                }
            } else {
                System.out.println("⚠ Файл не был загружен или пустой");
            }
            
            // Обработка смены пароля
            // Нормализуем значения: null и пустые строки становятся null
            String normalizedNewPassword = (newPassword != null && !newPassword.trim().isEmpty()) ? newPassword.trim() : null;
            String normalizedConfirmPassword = (confirmPassword != null && !confirmPassword.trim().isEmpty()) ? confirmPassword.trim() : null;
            
            // Пароль меняется ТОЛЬКО если заполнены ОБА поля
            if (normalizedNewPassword != null || normalizedConfirmPassword != null) {
                // Если заполнено только одно поле - ошибка
                if (normalizedNewPassword != null && normalizedConfirmPassword == null) {
                    model.addAttribute("error", "Подтвердите новый пароль");
                    model.addAttribute("user", currentUser);
                    return "profile/edit";
                }
                
                if (normalizedNewPassword == null && normalizedConfirmPassword != null) {
                    model.addAttribute("error", "Введите новый пароль");
                    model.addAttribute("user", currentUser);
                    return "profile/edit";
                }
                
                // Если заполнены оба поля - проверяем совпадение
                if (normalizedNewPassword != null && normalizedConfirmPassword != null && 
                    !normalizedNewPassword.equals(normalizedConfirmPassword)) {
                    model.addAttribute("error", "Новые пароли не совпадают");
                    model.addAttribute("user", currentUser);
                    return "profile/edit";
                }
                
                // Устанавливаем новый пароль
                currentUser.setPassword(userService.getPasswordEncoder().encode(normalizedNewPassword));
                System.out.println("✓ Пароль изменен");
            } else {
                // Если оба поля пустые - пароль НЕ меняется, всё ОК
                System.out.println("✓ Пароль не изменяется (поля пустые)");
            }
            
            // Сохраняем обновленного пользователя напрямую через repository
            System.out.println("\n=== СОХРАНЕНИЕ ПОЛЬЗОВАТЕЛЯ В БД ===");
            System.out.println("profileImage перед сохранением: " + currentUser.getProfileImage());
            System.out.println("ID пользователя: " + currentUser.getId());
            
            // Сохраняем напрямую через repository для гарантии
            User savedUser = userRepository.save(currentUser);
            System.out.println("✓ Пользователь сохранен через repository. ID: " + savedUser.getId());
            
            // Сразу проверяем что сохранилось
            User verifyUser = userRepository.findById(savedUser.getId()).orElse(null);
            if (verifyUser != null) {
                System.out.println("✓ Проверка БД сразу после сохранения:");
                System.out.println("  - profileImage: " + verifyUser.getProfileImage());
                System.out.println("  - firstName: " + verifyUser.getFirstName());
                System.out.println("  - lastName: " + verifyUser.getLastName());
                
                if (verifyUser.getProfileImage() == null || verifyUser.getProfileImage().isEmpty()) {
                    System.err.println("❌ ВНИМАНИЕ: profileImage НЕ сохранен в БД!");
                    System.err.println("❌ Попытка сохранить еще раз...");
                    verifyUser.setProfileImage(currentUser.getProfileImage());
                    userRepository.save(verifyUser);
                    System.out.println("✓ Повторное сохранение выполнено");
                } else {
                    System.out.println("✓✓✓ УСПЕХ: profileImage сохранен: " + verifyUser.getProfileImage());
                }
            }
            
            // Обновляем пользователя в сессии
            updateUserInSession(savedUser.getId());
            System.out.println("✓ Пользователь обновлен в сессии");
            
            System.out.println("=== РЕДИРЕКТ НА ПРОФИЛЬ ===\n");
            
            return "redirect:/profile?success=true";
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Произошла ошибка: " + e.getMessage());
            return "profile/edit";
        }
    }
    
    private String saveProfileImage(MultipartFile file) throws IOException {
        String baseDir = System.getProperty("user.dir");
        System.out.println("=== НАЧАЛО ЗАГРУЗКИ ФОТО ===");
        System.out.println("Рабочая директория: " + baseDir);
        
        // Определяем путь для сохранения
        Path uploadPath = null;
        Path[] sourcePaths = {
            Paths.get(baseDir, "cinetamica", "src", "main", "resources", "static", "uploads"),
            Paths.get(baseDir, "src", "main", "resources", "static", "uploads")
        };
        
        // Находим существующий путь или создаем новый
        for (Path path : sourcePaths) {
            if (Files.exists(path.getParent())) {
                uploadPath = path;
                break;
            }
        }
        
        // Если не нашли, создаем в первом месте
        if (uploadPath == null) {
            uploadPath = sourcePaths[0];
        }
        
        // Создаем директорию если не существует
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            System.out.println("✓ Создана директория: " + uploadPath.toAbsolutePath());
        }
        
        // Генерируем уникальное имя файла
        String originalFileName = file.getOriginalFilename();
        String fileExtension = ".jpg";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf(".")).toLowerCase();
        }
        String fileName = UUID.randomUUID().toString() + fileExtension;
        
        // Сохраняем файл
        Path filePath = uploadPath.resolve(fileName);
        byte[] fileBytes = file.getBytes();
        Files.write(filePath, fileBytes);
        
        System.out.println("✓ Файл сохранен: " + filePath.toAbsolutePath());
        System.out.println("✓ Размер: " + Files.size(filePath) + " байт");
        System.out.println("✓ Имя файла: " + fileName);
        
        // Копируем в target для доступа через веб-сервер
        Path[] targetPaths = {
            Paths.get(baseDir, "cinetamica", "target", "classes", "static", "uploads"),
            Paths.get(baseDir, "target", "classes", "static", "uploads")
        };
        
        for (Path targetPath : targetPaths) {
            if (Files.exists(targetPath.getParent())) {
                if (!Files.exists(targetPath)) {
                    Files.createDirectories(targetPath);
                }
                Path targetFilePath = targetPath.resolve(fileName);
                try {
                    Files.write(targetFilePath, fileBytes);
                    System.out.println("✓ Скопировано в target: " + targetFilePath.toAbsolutePath());
                } catch (Exception e) {
                    System.out.println("⚠ Ошибка копирования в target: " + e.getMessage());
                }
            }
        }
        
        String fileUrl = "/uploads/" + fileName;
        System.out.println("✓ URL файла: " + fileUrl);
        System.out.println("=== КОНЕЦ ЗАГРУЗКИ ===");
        
        return fileUrl;
    }
    
    @GetMapping("/top-up")
    public String topUpPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User sessionUser = (User) auth.getPrincipal();
        
        // Всегда получаем актуального пользователя из БД для отображения правильного баланса
        User user = userRepository.findById(sessionUser.getId())
                .orElse(sessionUser);
        
        model.addAttribute("user", user);
        return "profile/top-up";
    }
    
    @PostMapping("/top-up")
    public String topUpBalance(@RequestParam("amount") Double amount, 
                               RedirectAttributes redirectAttributes) {
        try {
            if (amount == null || amount <= 0) {
                redirectAttributes.addFlashAttribute("error", "Сумма должна быть больше 0");
                return "redirect:/profile/top-up";
            }
            
            if (amount < 100) {
                redirectAttributes.addFlashAttribute("error", "Минимальная сумма пополнения: 100 сом");
                return "redirect:/profile/top-up";
            }
            
            if (amount > 50000) {
                redirectAttributes.addFlashAttribute("error", "Максимальная сумма пополнения: 50,000 сом");
                return "redirect:/profile/top-up";
            }
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User sessionUser = (User) auth.getPrincipal();
            
            User currentUser = userRepository.findById(sessionUser.getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            // Получаем старый баланс для логирования
            Double oldBalance = currentUser.getBalance();
            
            // Пополняем баланс
            currentUser.addBalance(amount);
            userRepository.save(currentUser);
            
            // Обновляем пользователя из БД для получения актуального баланса
            User savedUser = userRepository.findById(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден после сохранения"));
            
            // Обновляем пользователя в сессии
            updateUserInSession(savedUser.getId());
            
            System.out.println("=== ПОПОЛНЕНИЕ БАЛАНСА ===");
            System.out.println("Пользователь: " + savedUser.getUsername());
            System.out.println("Старый баланс: " + oldBalance + " сом");
            System.out.println("Сумма пополнения: " + amount + " сом");
            System.out.println("Новый баланс: " + savedUser.getBalance() + " сом");
            System.out.println("==========================");
            
            redirectAttributes.addFlashAttribute("success", 
                "Баланс успешно пополнен на " + amount + " сом. Текущий баланс: " + savedUser.getBalance() + " сом");
            
            // Обновляем user в модели для отображения нового баланса
            redirectAttributes.addFlashAttribute("user", savedUser);
            
            return "redirect:/profile/top-up?success=true";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при пополнении баланса: " + e.getMessage());
            return "redirect:/profile/top-up";
        }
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

