package com.example.userservice.controller;

import com.example.userservice.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final Map<Long, User> userRepository = new HashMap<>();
    
    public UserController() {
        userRepository.put(1L, new User(1L, "Иванов Иван Иванович", 
            "г. Москва, ул. Ленина, д. 1, кв. 10", "+7 (999) 123-45-67", 
            "ivan.ivanov@example.com"));
        userRepository.put(2L, new User(2L, "Петрова Анна Сергеевна", 
            "г. Санкт-Петербург, пр. Невский, д. 25, кв. 15", 
            "+7 (912) 345-67-89", "anna.petrova@example.com"));
        userRepository.put(3L, new User(3L, "Сидоров Алексей Владимирович", 
            "г. Новосибирск, ул. Советская, д. 5, кв. 42", 
            "+7 (913) 987-65-43", "alexey.sidorov@example.com"));
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        User user = userRepository.get(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }
}