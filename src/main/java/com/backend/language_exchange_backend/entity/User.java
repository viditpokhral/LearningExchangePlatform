package com.backend.language_exchange_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User Entity - Represents a user in the language exchange platform
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_username", columnList = "username"),
    @Index(name = "idx_users_email", columnList = "email"),
    @Index(name = "idx_users_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(min = 3, max = 50)
    @Column(unique = true, nullable = false)
    private String username;
    
    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    private String email;
    
    @NotBlank
    @Size(min = 6)
    @Column(nullable = false)
    private String password;
    
    @NotBlank
    @Column(nullable = false)
    private String nativeLanguage;
    
    @NotBlank
    @Column(nullable = false)
    private String learningLanguage;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.BEGINNER;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.OFFLINE;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Column(nullable = false)
    private Integer reportCount = 0;
    
    @Column(nullable = false)
    private Integer totalConversations = 0;
    
    @Column(nullable = false)
    private Long totalMinutesSpoken = 0L;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    private LocalDateTime lastActiveAt;
    
    @OneToMany(mappedBy = "user1", cascade = CascadeType.ALL)
    private Set<Match> matchesAsUser1 = new HashSet<>();
    
    @OneToMany(mappedBy = "user2", cascade = CascadeType.ALL)
    private Set<Match> matchesAsUser2 = new HashSet<>();
    
    @OneToMany(mappedBy = "reporter", cascade = CascadeType.ALL)
    private Set<Report> reportsMade = new HashSet<>();
    
    @OneToMany(mappedBy = "reportedUser", cascade = CascadeType.ALL)
    private Set<Report> reportsReceived = new HashSet<>();
    
    /**
     * User proficiency levels in their learning language
     */
    public enum ProficiencyLevel {
        BEGINNER,       // A1-A2
        INTERMEDIATE,   // B1-B2
        ADVANCED,       // C1-C2
        NATIVE          // Native speaker
    }
    
    /**
     * Current status of the user
     */
    public enum UserStatus {
        ONLINE,     // User is online and available
        OFFLINE,    // User is offline
        IN_CALL,    // User is currently in a call
        SEARCHING   // User is searching for a match
    }
}