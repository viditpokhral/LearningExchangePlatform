package com.backend.language_exchange_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank
        @Size(min = 3, max = 50)
        private String username;
        
        @NotBlank
        @Email
        private String email;
        
        @NotBlank
        @Size(min = 6)
        private String password;
        
        @NotBlank
        private String nativeLanguage;
        
        @NotBlank
        private String learningLanguage;
        
        private String proficiencyLevel;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank
        private String username;
        
        @NotBlank
        private String password;
    }
    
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
        
        public AuthResponse(String token, Long id, String username, String email, 
                           String nativeLanguage, String learningLanguage) {
            this.token = token;
            this.id = id;
            this.username = username;
            this.email = email;
            this.nativeLanguage = nativeLanguage;
            this.learningLanguage = learningLanguage;
        }
    }
}