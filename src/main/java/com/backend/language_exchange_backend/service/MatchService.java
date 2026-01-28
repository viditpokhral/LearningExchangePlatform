package com.backend.language_exchange_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.language_exchange_backend.dto.MatchDTO;
import com.backend.language_exchange_backend.entity.Conversation;
import com.backend.language_exchange_backend.entity.Match;
import com.backend.language_exchange_backend.entity.User;
import com.backend.language_exchange_backend.repository.ConversationRepository;
import com.backend.language_exchange_backend.repository.MatchRepository;
import com.backend.language_exchange_backend.repository.UserRepository;

@Service
public class MatchService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchRepository matchRepository;
    
    @Autowired
    private ConversationRepository conversationRepository;
    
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
        userRepository.save(currentUser);
        
        // Find compatible users
        List<User> compatibleUsers = userRepository.findCompatibleUsers(
            currentUser.getNativeLanguage(),
            currentUser.getLearningLanguage(),
            currentUser.getId()
        );
        
        if (compatibleUsers.isEmpty()) {
            // No match found yet, user remains in SEARCHING state
            return null;
        }
        
        // Match with the first compatible user
        User partner = compatibleUsers.get(0);
        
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
        
        return buildMatchResponse(match, partner);
    }
    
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
        match.setStatus(Match.MatchStatus.ACTIVE);
        match.setStartedAt(LocalDateTime.now());
        matchRepository.save(match);
        
        User partner = match.getUser1().getId().equals(currentUser.getId()) ? 
            match.getUser2() : match.getUser1();
        
        return buildMatchResponse(match, partner);
    }
    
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
        
        // Update user status to ONLINE
        currentUser.setStatus(User.UserStatus.ONLINE);
        userRepository.save(currentUser);
        
        // Update partner status if they've also ended
        User partner = match.getUser1().getId().equals(currentUser.getId()) ? 
            match.getUser2() : match.getUser1();
        
        if (partner.getStatus() == User.UserStatus.IN_CALL) {
            // Partner is still in call, keep their status
        } else {
            partner.setStatus(User.UserStatus.ONLINE);
            userRepository.save(partner);
        }
    }
    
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
            response.setMyRating(myRating);
            response.setPartnerRating(partnerRating);
            
            return response;
        }).collect(Collectors.toList());
    }
    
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
    
    private MatchDTO.MatchResponse.UserInfo buildUserInfo(User user) {
        MatchDTO.MatchResponse.UserInfo userInfo = new MatchDTO.MatchResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNativeLanguage(user.getNativeLanguage());
        userInfo.setLearningLanguage(user.getLearningLanguage());
        userInfo.setProficiencyLevel(user.getProficiencyLevel().toString());
        return userInfo;
    }
}