package com.backend.language_exchange_backend.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ReportDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReportRequest {
        @NotNull
        private Long reportedUserId;
        
        private Long matchId;
        
        @NotBlank
        private String reason;
        
        @NotBlank
        private String description;
    }
    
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
    }
}