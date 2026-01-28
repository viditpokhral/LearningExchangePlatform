package com.backend.language_exchange_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Conversation Entity - Stores details about completed conversations
 */
@Entity
@Table(name = "conversations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "match_id", nullable = false, unique = true)
    private Match match;
    
    @Column(nullable = false)
    private Long durationSeconds = 0L;
    
    @Column(nullable = true)
    private Integer ratingUser1;
    
    @Column(nullable = true)
    private Integer ratingUser2;
    
    @Column(length = 1000)
    private String feedbackUser1;
    
    @Column(length = 1000)
    private String feedbackUser2;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Calculate average rating from both users
     */
    public Double getAverageRating() {
        if (ratingUser1 != null && ratingUser2 != null) {
            return (ratingUser1 + ratingUser2) / 2.0;
        } else if (ratingUser1 != null) {
            return ratingUser1.doubleValue();
        } else if (ratingUser2 != null) {
            return ratingUser2.doubleValue();
        }
        return null;
    }
    
    /**
     * Get duration in minutes
     */
    public Long getDurationInMinutes() {
        return durationSeconds / 60;
    }
}