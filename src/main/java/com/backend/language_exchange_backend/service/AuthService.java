package com.backend.language_exchange_backend.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.language_exchange_backend.dto.AuthDTO;
import com.backend.language_exchange_backend.entity.User;
import com.backend.language_exchange_backend.repository.UserRepository;
import com.backend.language_exchange_backend.security.JwtUtils;

/**
 * Service for authentication operations
 */
@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * Register a new user
     */
    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        // Validate username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        
        // Validate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNativeLanguage(request.getNativeLanguage());
        user.setLearningLanguage(request.getLearningLanguage());
        
        // Set proficiency level
        try {
            user.setProficiencyLevel(User.ProficiencyLevel.valueOf(request.getProficiencyLevel().toUpperCase()));
        } catch (IllegalArgumentException e) {
            user.setProficiencyLevel(User.ProficiencyLevel.BEGINNER);
        }
        
        user.setStatus(User.UserStatus.OFFLINE);
        user.setLastActiveAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Auto-login after registration
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        return new AuthDTO.AuthResponse(
            jwt,
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getNativeLanguage(),
            user.getLearningLanguage(),
            user.getProficiencyLevel().toString()
        );
    }
    
    /**
     * Login user
     */
    @Transactional
    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Update user status to ONLINE
        user.setStatus(User.UserStatus.ONLINE);
        user.setLastActiveAt(LocalDateTime.now());
        userRepository.save(user);
        
        return new AuthDTO.AuthResponse(
            jwt,
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getNativeLanguage(),
            user.getLearningLanguage(),
            user.getProficiencyLevel().toString()
        );
    }
    
    /**
     * Logout user
     */
    @Transactional
    public void logout(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setStatus(User.UserStatus.OFFLINE);
        user.setLastActiveAt(LocalDateTime.now());
        userRepository.save(user);
    }
}