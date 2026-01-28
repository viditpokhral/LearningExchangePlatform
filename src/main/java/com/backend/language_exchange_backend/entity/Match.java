package com.backend.language_exchange_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Match Entity - Represents a match between two users for language exchange
 */
@Entity
@Table(name = "matches", indexes = {
    @Index(name = "idx_matches_status", columnList = "status"),
    @Index(name = "idx_matches_room_id", columnList = "roomId")
})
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
    
    @Column(nullable = false, unique = true)
    private String roomId;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime endedAt;
    
    @OneToOne(mappedBy = "match", cascade = CascadeType.ALL)
    private Conversation conversation;
    
    /**
     * Status of the match/call
     */
    public enum MatchStatus {
        PENDING,    // Match created, waiting to connect
        ACTIVE,     // Call in progress
        COMPLETED,  // Call ended normally
        CANCELLED   // Match cancelled before call started
    }
    
    /**
     * Calculate the duration of the call in seconds
     */
    public Long getDurationInSeconds() {
        if (startedAt != null && endedAt != null) {
            return java.time.Duration.between(startedAt, endedAt).getSeconds();
        }
        return 0L;
    }
    
    /**
     * Calculate the duration of the call in minutes
     */
    public Long getDurationInMinutes() {
        return getDurationInSeconds() / 60;
    }
}