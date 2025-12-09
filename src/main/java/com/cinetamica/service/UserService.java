package com.cinetamica.service;

import com.cinetamica.model.User;
import com.cinetamica.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
    public User saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    
    // Смена пароля с проверкой таймлимита
    public boolean changePassword(User user, String oldPassword, String newPassword) {
        // Проверка старого пароля
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        
        // Проверка возможности смены пароля
        if (!user.canChangePassword()) {
            throw new RuntimeException("Вы можете менять пароль только раз в 7 дней");
        }
        
        // Установка нового пароля
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(java.time.LocalDateTime.now());
        userRepository.save(user);
        return true;
    }
    
    // Обновление профиля (без пароля)
    public User updateProfile(User user) {
        return userRepository.save(user);
    }
    
    // Получить PasswordEncoder для использования в контроллерах
    public PasswordEncoder getPasswordEncoder() {
        return passwordEncoder;
    }
}
