package com.backend.language_exchange_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTOs for Match operations
 */
public class MatchDTO {
    
    /**
     * User information nested class - shared across DTOs
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String nativeLanguage;
        private String learningLanguage;
        private String proficiencyLevel;
    }
    
    /**
     * Match response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchResponse {
        private Long matchId;
        private String roomId;
        private UserInfo partner;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime startedAt;
    }
    
    /**
     * Match history response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchHistoryResponse {
        private Long matchId;
        private UserInfo partner;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime endedAt;
        private Long durationSeconds;
        private Long durationMinutes;
        private Integer myRating;
        private Integer partnerRating;
    }
    
    /**
     * End call request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EndCallRequest {
        private Integer rating;
        private String feedback;
    }
    
    /**
     * Match statistics DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchStatsResponse {
        private Long totalMatches;
        private Long totalMinutesSpoken;
        private Double averageCallDuration;
        private Double averageRating;
    }
}