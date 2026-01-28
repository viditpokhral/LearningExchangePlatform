package com.backend.language_exchange_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.language_exchange_backend.dto.MatchDTO;
import com.backend.language_exchange_backend.service.MatchService;

import jakarta.validation.Valid;

/**
 * REST Controller for match and call operations
 */
@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MatchController {
    
    @Autowired
    private MatchService matchService;
    
    /**
     * Find a language exchange partner
     * POST /api/matches/find
     */
    @PostMapping("/find")
    public ResponseEntity<?> findMatch(Authentication authentication) {
        try {
            MatchDTO.MatchResponse response = matchService.findMatch(authentication.getName());
            
            if (response == null) {
                return ResponseEntity.accepted().body("Searching for a match... Please wait.");
            }
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Start a call
     * POST /api/matches/{matchId}/start
     */
    @PostMapping("/{matchId}/start")
    public ResponseEntity<?> startCall(
            @PathVariable Long matchId,
            Authentication authentication) {
        try {
            MatchDTO.MatchResponse response = matchService.startCall(matchId, authentication.getName());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * End a call with rating and feedback
     * POST /api/matches/{matchId}/end
     */
    @PostMapping("/{matchId}/end")
    public ResponseEntity<?> endCall(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchDTO.EndCallRequest request,
            Authentication authentication) {
        try {
            matchService.endCall(matchId, authentication.getName(), request);
            return ResponseEntity.ok("Call ended successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Get match history
     * GET /api/matches/history
     */
    @GetMapping("/history")
    public ResponseEntity<?> getMatchHistory(Authentication authentication) {
        try {
            List<MatchDTO.MatchHistoryResponse> history = 
                matchService.getMatchHistory(authentication.getName());
            return ResponseEntity.ok(history);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Get match statistics
     * GET /api/matches/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getMatchStats(Authentication authentication) {
        try {
            MatchDTO.MatchStatsResponse stats = 
                matchService.getMatchStats(authentication.getName());
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}