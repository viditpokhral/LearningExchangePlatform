package com.backend.language_exchange_backend.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.backend.language_exchange_backend.dto.WebRTCSignalDTO;

/**
 * WebSocket controller for WebRTC signaling
 * Handles SDP offers/answers and ICE candidates exchange
 */
@Controller
public class WebRTCSignalingController {
    
    private static final Logger logger = LoggerFactory.getLogger(WebRTCSignalingController.class);
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Handle room join requests
     */
    @MessageMapping("/webrtc/join")
    public void handleJoinRoom(@Payload WebRTCSignalDTO.JoinRoomMessage message) {
        logger.info("User {} joining room {}", message.getUsername(), message.getRoomId());
        
        // Notify the room that a user has joined
        WebRTCSignalDTO.UserJoinedMessage notification = new WebRTCSignalDTO.UserJoinedMessage(
            message.getRoomId(),
            message.getUsername(),
            true  // Will be set based on room state
        );
        
        messagingTemplate.convertAndSend("/topic/room/" + message.getRoomId() + "/user-joined", notification);
    }
    
    /**
     * Handle room leave requests
     */
    @MessageMapping("/webrtc/leave")
    public void handleLeaveRoom(@Payload WebRTCSignalDTO.LeaveRoomMessage message) {
        logger.info("User {} leaving room {}", message.getUsername(), message.getRoomId());
        
        // Notify the room that a user has left
        WebRTCSignalDTO.UserLeftMessage notification = new WebRTCSignalDTO.UserLeftMessage(
            message.getRoomId(),
            message.getUsername()
        );
        
        messagingTemplate.convertAndSend("/topic/room/" + message.getRoomId() + "/user-left", notification);
    }
    
    /**
     * Handle WebRTC SDP offers
     */
    @MessageMapping("/webrtc/offer")
    public void handleOffer(@Payload WebRTCSignalDTO.SDPMessage offer) {
        logger.info("Forwarding offer from {} to {} in room {}", 
                   offer.getFrom(), offer.getTo(), offer.getRoomId());
        
        // Send offer to the specific user
        messagingTemplate.convertAndSend(
            "/topic/room/" + offer.getRoomId() + "/offer",
            offer
        );
    }
    
    /**
     * Handle WebRTC SDP answers
     */
    @MessageMapping("/webrtc/answer")
    public void handleAnswer(@Payload WebRTCSignalDTO.SDPMessage answer) {
        logger.info("Forwarding answer from {} to {} in room {}", 
                   answer.getFrom(), answer.getTo(), answer.getRoomId());
        
        // Send answer to the specific user
        messagingTemplate.convertAndSend(
            "/topic/room/" + answer.getRoomId() + "/answer",
            answer
        );
    }
    
    /**
     * Handle ICE candidates
     */
    @MessageMapping("/webrtc/ice-candidate")
    public void handleIceCandidate(@Payload WebRTCSignalDTO.ICECandidateMessage candidate) {
        logger.info("Forwarding ICE candidate from {} to {} in room {}", 
                   candidate.getFrom(), candidate.getTo(), candidate.getRoomId());
        
        // Send ICE candidate to the specific user
        messagingTemplate.convertAndSend(
            "/topic/room/" + candidate.getRoomId() + "/ice-candidate",
            candidate
        );
    }
}