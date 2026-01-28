package com.backend.language_exchange_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user1_id", nullable = false)
    private User user1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user2_id", nullable = false)
    private User user2;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status = MatchStatus.PENDING;
    
    @Column(nullable = false)
    private String roomId;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime endedAt;
    
    @OneToOne(mappedBy = "match", cascade = CascadeType.ALL)
    private Conversation conversation;
    
    public enum MatchStatus {
        PENDING,    // Match created, waiting to connect
        ACTIVE,     // Call in progress
        COMPLETED,  // Call ended normally
        CANCELLED   // Match cancelled before call started
    }
    
    public Long getDurationInSeconds() {
        if (startedAt != null && endedAt != null) {
            return java.time.Duration.between(startedAt, endedAt).getSeconds();
        }
        return 0L;
    }
}