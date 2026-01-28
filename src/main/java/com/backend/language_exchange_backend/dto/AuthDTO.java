package com.backend.language_exchange_backend.dto;

// import com.fasterxml.jackson.annotation.JsonSetter;
// import com.fasterxml.jackson.annotation.Nulls;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs for Authentication operations
 */
public class AuthDTO {
    
    /**
     * Registration request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        private String email;
        

        // TODO Later Enable stronger Password policy
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
        
        @NotBlank(message = "Native language is required")
        private String nativeLanguage;
        
        @NotBlank(message = "Learning language is required")
        private String learningLanguage;
        
        // @JsonSetter(nulls = Nulls.SKIP)
        private String proficiencyLevel = "BEGINNER";

    }
    
    /**
     * Login request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;
        
        @NotBlank(message = "Password is required")
        private String password;
    }
    
    /**
     * Authentication response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String type = "Bearer";
        private Long id;
        private String username;
        private String email;
        private String nativeLanguage;
        private String learningLanguage;
        private String proficiencyLevel;
        
        public AuthResponse(String token, Long id, String username, String email, 
                           String nativeLanguage, String learningLanguage, String proficiencyLevel) {
            this.token = token;
            this.id = id;
            this.username = username;
            this.email = email;
            this.nativeLanguage = nativeLanguage;
            this.learningLanguage = learningLanguage;
            this.proficiencyLevel = proficiencyLevel;
        }
    }
}