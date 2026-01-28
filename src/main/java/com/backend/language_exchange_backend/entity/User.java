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

@Entity
@Table(name = "users")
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
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "user1", cascade = CascadeType.ALL)
    private Set<Match> matchesAsUser1 = new HashSet<>();
    
    @OneToMany(mappedBy = "user2", cascade = CascadeType.ALL)
    private Set<Match> matchesAsUser2 = new HashSet<>();
    
    @OneToMany(mappedBy = "reporter", cascade = CascadeType.ALL)
    private Set<Report> reportsMade = new HashSet<>();
    
    @OneToMany(mappedBy = "reportedUser", cascade = CascadeType.ALL)
    private Set<Report> reportsReceived = new HashSet<>();
    
    public enum ProficiencyLevel {
        BEGINNER, INTERMEDIATE, ADVANCED, NATIVE
    }
    
    public enum UserStatus {
        ONLINE, OFFLINE, IN_CALL, SEARCHING
    }
}