package com.backend.language_exchange_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Conversation;

/**
 * Repository for Conversation entity operations
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    /**
     * Find conversation by match ID
     */
    Optional<Conversation> findByMatchId(Long matchId);
    
    /**
     * Get all conversations for a user
     */
    @Query("SELECT c FROM Conversation c WHERE c.match.user1.id = :userId OR c.match.user2.id = :userId " +
           "ORDER BY c.createdAt DESC")
    List<Conversation> findConversationsByUserId(@Param("userId") Long userId);
    
    /**
     * Calculate average conversation duration for a user
     */
    @Query("SELECT AVG(c.durationSeconds) FROM Conversation c " +
           "WHERE c.match.user1.id = :userId OR c.match.user2.id = :userId")
    Double findAverageConversationDurationByUserId(@Param("userId") Long userId);
    
    /**
     * Calculate total speaking time for a user (in minutes)
     */
    @Query("SELECT SUM(c.durationSeconds) / 60 FROM Conversation c " +
           "WHERE c.match.user1.id = :userId OR c.match.user2.id = :userId")
    Long findTotalSpeakingTimeByUserId(@Param("userId") Long userId);
}