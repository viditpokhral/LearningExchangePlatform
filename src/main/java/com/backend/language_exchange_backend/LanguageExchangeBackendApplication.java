package com.backend.language_exchange_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Language Exchange Platform
 * 
 * This application provides:
 * - User authentication with JWT
 * - Smart language partner matching
 * - WebRTC signaling for voice calls
 * - Call session management
 * - Rating and feedback system
 * - User reporting and safety features
 */
@SpringBootApplication
public class LanguageExchangeBackendApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LanguageExchangeBackendApplication.class, args);
        System.out.println("========================================");
        System.out.println("Language Exchange Platform Started!");
        System.out.println("========================================");
        System.out.println("Server: http://localhost:8080");
        System.out.println("H2 Console: http://localhost:8080/h2-console");
        System.out.println("WebSocket: ws://localhost:8080/ws");
        System.out.println("========================================");
    }
}