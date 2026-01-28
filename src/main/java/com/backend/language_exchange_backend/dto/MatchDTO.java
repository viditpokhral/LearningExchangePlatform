package com.backend.language_exchange_backend.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class MatchDTO {
    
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
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchHistoryResponse {
        private Long matchId;
        private MatchResponse.UserInfo partner;  // Fixed: Fully qualified nested class reference
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime endedAt;
        private Long durationSeconds;
        private Integer myRating;
        private Integer partnerRating;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EndCallRequest {
        private Integer rating;
        private String feedback;
    }
}
