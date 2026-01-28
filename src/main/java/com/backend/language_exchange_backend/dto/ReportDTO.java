package com.backend.language_exchange_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTOs for Report operations
 */
public class ReportDTO {
    
    /**
     * Create report request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReportRequest {
        @NotNull(message = "Reported user ID is required")
        private Long reportedUserId;
        
        private Long matchId;
        
        @NotBlank(message = "Reason is required")
        private String reason;
        
        @NotBlank(message = "Description is required")
        private String description;
    }
    
    /**
     * Report response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportResponse {
        private Long id;
        private Long reporterId;
        private String reporterUsername;
        private Long reportedUserId;
        private String reportedUsername;
        private Long matchId;
        private String reason;
        private String description;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime resolvedAt;
        private String adminNotes;
    }
}