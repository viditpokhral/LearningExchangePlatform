package com.backend.language_exchange_backend.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.language_exchange_backend.entity.User;
import com.backend.language_exchange_backend.repository.UserRepository;

/**
 * REST Controller for user profile operations
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get current user profile
     * GET /api/users/profile
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("username", user.getUsername());
            profile.put("email", user.getEmail());
            profile.put("nativeLanguage", user.getNativeLanguage());
            profile.put("learningLanguage", user.getLearningLanguage());
            profile.put("proficiencyLevel", user.getProficiencyLevel());
            profile.put("status", user.getStatus());
            profile.put("totalConversations", user.getTotalConversations());
            profile.put("totalMinutesSpoken", user.getTotalMinutesSpoken());
            profile.put("createdAt", user.getCreatedAt());
            profile.put("lastActiveAt", user.getLastActiveAt());
            
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Update user profile
     * PUT /api/users/profile
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestBody Map<String, String> updates,
            Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Update allowed fields
            if (updates.containsKey("nativeLanguage")) {
                user.setNativeLanguage(updates.get("nativeLanguage"));
            }
            if (updates.containsKey("learningLanguage")) {
                user.setLearningLanguage(updates.get("learningLanguage"));
            }
            if (updates.containsKey("proficiencyLevel")) {
                try {
                    user.setProficiencyLevel(
                        User.ProficiencyLevel.valueOf(updates.get("proficiencyLevel").toUpperCase())
                    );
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body("Invalid proficiency level");
                }
            }
            
            user.setLastActiveAt(LocalDateTime.now());
            userRepository.save(user);
            
            return ResponseEntity.ok("Profile updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Update user status
     * PUT /api/users/status
     */
    @PutMapping("/status")
    public ResponseEntity<?> updateStatus(
            @RequestParam String status,
            Authentication authentication) {
        try {
            User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            try {
                user.setStatus(User.UserStatus.valueOf(status.toUpperCase()));
                user.setLastActiveAt(LocalDateTime.now());
                userRepository.save(user);
                
                return ResponseEntity.ok("Status updated successfully");
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid status");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}