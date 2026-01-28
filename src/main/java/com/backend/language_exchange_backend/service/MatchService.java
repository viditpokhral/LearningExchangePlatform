package com.backend.language_exchange_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.language_exchange_backend.dto.MatchDTO;
import com.backend.language_exchange_backend.entity.Conversation;
import com.backend.language_exchange_backend.entity.Match;
import com.backend.language_exchange_backend.entity.User;
import com.backend.language_exchange_backend.repository.ConversationRepository;
import com.backend.language_exchange_backend.repository.MatchRepository;
import com.backend.language_exchange_backend.repository.UserRepository;

/**
 * Service for match and call operations
 */
@Service
public class MatchService {
    
    private static final Logger logger = LoggerFactory.getLogger(MatchService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchRepository matchRepository;
    
    @Autowired
    private ConversationRepository conversationRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Find a compatible language partner
     */
    @Transactional
    public MatchDTO.MatchResponse findMatch(String username) {
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if user already has an active match
        if (matchRepository.findActiveMatchByUserId(currentUser.getId()).isPresent()) {
            throw new RuntimeException("User already has an active match");
        }
        
        // Update user status to SEARCHING
        currentUser.setStatus(User.UserStatus.SEARCHING);
        currentUser.setLastActiveAt(LocalDateTime.now());
        userRepository.save(currentUser);
        
        logger.info("User {} is searching for a match", username);
        
        // Find compatible users
        List<User> compatibleUsers = userRepository.findCompatibleUsers(
            currentUser.getNativeLanguage(),
            currentUser.getLearningLanguage(),
            currentUser.getId()
        );
        
        if (compatibleUsers.isEmpty()) {
            logger.info("No compatible users found for {}", username);
            return null;
        }
        
        // Match with the first compatible user
        User partner = compatibleUsers.get(0);
        logger.info("Found match: {} <-> {}", currentUser.getUsername(), partner.getUsername());
        
        // Create match
        Match match = new Match();
        match.setUser1(currentUser);
        match.setUser2(partner);
        match.setStatus(Match.MatchStatus.PENDING);
        match.setRoomId(UUID.randomUUID().toString());
        matchRepository.save(match);
        
        // Update both users' status
        currentUser.setStatus(User.UserStatus.IN_CALL);
        partner.setStatus(User.UserStatus.IN_CALL);
        userRepository.save(currentUser);
        userRepository.save(partner);
        
        // Notify both users about the match via WebSocket
        MatchDTO.MatchResponse response1 = buildMatchResponse(match, partner);
        MatchDTO.MatchResponse response2 = buildMatchResponse(match, currentUser);
        
        messagingTemplate.convertAndSendToUser(
            currentUser.getUsername(),
            "/queue/match-found",
            response1
        );
        
        messagingTemplate.convertAndSendToUser(
            partner.getUsername(),
            "/queue/match-found",
            response2
        );
        
        return response1;
    }
    
    /**
     * Start a call
     */
    @Transactional
    public MatchDTO.MatchResponse startCall(Long matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));
        
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verify user is part of the match
        if (!match.getUser1().getId().equals(currentUser.getId()) && 
            !match.getUser2().getId().equals(currentUser.getId())) {
            throw new RuntimeException("User is not part of this match");
        }
        
        // Update match status
        if (match.getStatus() == Match.MatchStatus.PENDING) {
            match.setStatus(Match.MatchStatus.ACTIVE);
            match.setStartedAt(LocalDateTime.now());
            matchRepository.save(match);
            
            logger.info("Call started for match {} in room {}", matchId, match.getRoomId());
        }
        
        User partner = match.getUser1().getId().equals(currentUser.getId()) ? 
            match.getUser2() : match.getUser1();
        
        return buildMatchResponse(match, partner);
    }
    
    /**
     * End a call with rating and feedback
     */
    @Transactional
    public void endCall(Long matchId, String username, MatchDTO.EndCallRequest request) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));
        
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Verify user is part of the match
        if (!match.getUser1().getId().equals(currentUser.getId()) && 
            !match.getUser2().getId().equals(currentUser.getId())) {
            throw new RuntimeException("User is not part of this match");
        }
        
        // Update match status
        match.setStatus(Match.MatchStatus.COMPLETED);
        match.setEndedAt(LocalDateTime.now());
        matchRepository.save(match);
        
        logger.info("Call ended for match {} by user {}", matchId, username);
        
        // Create or update conversation
        Conversation conversation = conversationRepository.findByMatchId(matchId)
            .orElse(new Conversation());
        
        conversation.setMatch(match);
        conversation.setDurationSeconds(match.getDurationInSeconds());
        
        // Save rating and feedback
        if (match.getUser1().getId().equals(currentUser.getId())) {
            conversation.setRatingUser1(request.getRating());
            conversation.setFeedbackUser1(request.getFeedback());
        } else {
            conversation.setRatingUser2(request.getRating());
            conversation.setFeedbackUser2(request.getFeedback());
        }
        
        conversationRepository.save(conversation);
        
        // Update user statistics
        currentUser.setStatus(User.UserStatus.ONLINE);
        currentUser.setTotalConversations(currentUser.getTotalConversations() + 1);
        currentUser.setTotalMinutesSpoken(currentUser.getTotalMinutesSpoken() + match.getDurationInMinutes());
        currentUser.setLastActiveAt(LocalDateTime.now());
        userRepository.save(currentUser);
        
        // Update partner status
        User partner = match.getUser1().getId().equals(currentUser.getId()) ? 
            match.getUser2() : match.getUser1();
        
        partner.setStatus(User.UserStatus.ONLINE);
        partner.setLastActiveAt(LocalDateTime.now());
        userRepository.save(partner);
        
        // Notify partner that call ended
        messagingTemplate.convertAndSendToUser(
            partner.getUsername(),
            "/queue/call-ended",
            matchId
        );
    }
    
    /**
     * Get match history for a user
     */
    public List<MatchDTO.MatchHistoryResponse> getMatchHistory(String username) {
        User currentUser = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Match> matches = matchRepository.findCompletedMatchesByUserId(currentUser.getId());
        
        return matches.stream().map(match -> {
            User partner = match.getUser1().getId().equals(currentUser.getId()) ? 
                match.getUser2() : match.getUser1();
            
            Conversation conversation = conversationRepository.findByMatchId(match.getId())
                .orElse(null);
            
            Integer myRating = null;
            Integer partnerRating = null;
            
            if (conversation != null) {
                if (match.getUser1().getId().equals(currentUser.getId())) {
                    myRating = conversation.getRatingUser1();
                    partnerRating = conversation.getRatingUser2();
                } else {
                    myRating = conversation.getRatingUser2();
                    partnerRating = conversation.getRatingUser1();
                }
            }
            
            MatchDTO.MatchHistoryResponse response = new MatchDTO.MatchHistoryResponse();
            response.setMatchId(match.getId());
            response.setPartner(buildUserInfo(partner));
            response.setStatus(match.getStatus().toString());
            response.setCreatedAt(match.getCreatedAt());
            response.setEndedAt(match.getEndedAt());
            response.setDurationSeconds(match.getDurationInSeconds());
            response.setDurationMinutes(match.getDurationInMinutes());
            response.setMyRating(myRating);
            response.setPartnerRating(partnerRating);
            
            return response;
        }).collect(Collectors.toList());
    }
    
    /**
     * Get match statistics for a user
     */
    public MatchDTO.MatchStatsResponse getMatchStats(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Long totalMatches = matchRepository.countCompletedMatchesByUserId(user.getId());
        Long totalMinutes = conversationRepository.findTotalSpeakingTimeByUserId(user.getId());
        Double avgDuration = conversationRepository.findAverageConversationDurationByUserId(user.getId());
        
        // Calculate average rating
        List<Conversation> conversations = conversationRepository.findConversationsByUserId(user.getId());
        Double avgRating = conversations.stream()
            .map(Conversation::getAverageRating)
            .filter(rating -> rating != null)
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0.0);
        
        return new MatchDTO.MatchStatsResponse(
            totalMatches != null ? totalMatches : 0L,
            totalMinutes != null ? totalMinutes : 0L,
            avgDuration != null ? avgDuration / 60 : 0.0,  // Convert to minutes
            avgRating
        );
    }
    
    /**
     * Build match response DTO
     */
    private MatchDTO.MatchResponse buildMatchResponse(Match match, User partner) {
        MatchDTO.MatchResponse response = new MatchDTO.MatchResponse();
        response.setMatchId(match.getId());
        response.setRoomId(match.getRoomId());
        response.setPartner(buildUserInfo(partner));
        response.setStatus(match.getStatus().toString());
        response.setCreatedAt(match.getCreatedAt());
        response.setStartedAt(match.getStartedAt());
        return response;
    }
    
    /**
     * Build user info DTO
     */
    private MatchDTO.UserInfo buildUserInfo(User user) {
        return new MatchDTO.UserInfo(
            user.getId(),
            user.getUsername(),
            user.getNativeLanguage(),
            user.getLearningLanguage(),
            user.getProficiencyLevel().toString()
        );
    }
}