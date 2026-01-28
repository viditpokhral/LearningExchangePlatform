package com.backend.language_exchange_backend.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Report Entity - Stores user reports for inappropriate behavior
 */
@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_reports_status", columnList = "status"),
    @Index(name = "idx_reports_reported_user", columnList = "reported_user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user_id", nullable = false)
    private User reportedUser;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = true)
    private Match match;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportReason reason;
    
    @NotBlank
    @Column(length = 2000, nullable = false)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status = ReportStatus.PENDING;
    
    @Column(length = 1000)
    private String adminNotes;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    private LocalDateTime resolvedAt;
    
    /**
     * Reasons for reporting a user
     */
    public enum ReportReason {
        INAPPROPRIATE_LANGUAGE,
        HARASSMENT,
        SPAM,
        OFFENSIVE_BEHAVIOR,
        NO_RESPONSE,
        TECHNICAL_ISSUES,
        OTHER
    }
    
    /**
     * Status of the report
     */
    public enum ReportStatus {
        PENDING,        // Awaiting review
        UNDER_REVIEW,   // Being investigated
        RESOLVED,       // Action taken
        DISMISSED       // No action needed
    }
}