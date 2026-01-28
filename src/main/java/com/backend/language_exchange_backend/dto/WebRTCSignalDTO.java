package com.backend.language_exchange_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs for WebRTC signaling
 * These are used for establishing peer-to-peer connections between users
 */
public class WebRTCSignalDTO {
    
    /**
     * WebRTC Signal types
     */
    public enum SignalType {
        OFFER,          // SDP offer from caller
        ANSWER,         // SDP answer from callee
        ICE_CANDIDATE   // ICE candidate for connection
    }
    
    /**
     * Generic signaling message
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignalMessage {
        private SignalType type;
        private String roomId;
        private String from;
        private String to;
        private Object data;
    }
    
    /**
     * SDP Offer/Answer
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SDPMessage {
        private String type;        // "offer" or "answer"
        private String sdp;         // Session Description Protocol
        private String roomId;
        private String from;
        private String to;
    }
    
    /**
     * ICE Candidate
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ICECandidateMessage {
        private String candidate;
        private String sdpMid;
        private Integer sdpMLineIndex;
        private String roomId;
        private String from;
        private String to;
    }
    
    /**
     * Room join message
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JoinRoomMessage {
        private String roomId;
        private String username;
    }
    
    /**
     * Room leave message
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeaveRoomMessage {
        private String roomId;
        private String username;
    }
    
    /**
     * User joined notification
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserJoinedMessage {
        private String roomId;
        private String username;
        private Boolean isInitiator;
    }
    
    /**
     * User left notification
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserLeftMessage {
        private String roomId;
        private String username;
    }
    
    /**
     * Error message
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorMessage {
        private String error;
        private String message;
    }
}