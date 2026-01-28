package com.backend.language_exchange_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Match;

/**
 * Repository for Match entity operations
 */
@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    
    /**
     * Find match by room ID
     */
    Optional<Match> findByRoomId(String roomId);
    
    /**
     * Find active match for a user
     */
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "AND m.status IN ('PENDING', 'ACTIVE')")
    Optional<Match> findActiveMatchByUserId(@Param("userId") Long userId);
    
    /**
     * Get match history for a user
     */
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "ORDER BY m.createdAt DESC")
    List<Match> findMatchHistoryByUserId(@Param("userId") Long userId);
    
    /**
     * Get completed matches for a user
     */
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "AND m.status = 'COMPLETED' " +
           "ORDER BY m.endedAt DESC")
    List<Match> findCompletedMatchesByUserId(@Param("userId") Long userId);
    
    /**
     * Find matches by status
     */
    List<Match> findByStatus(Match.MatchStatus status);
    
    /**
     * Count total matches for a user
     */
    @Query("SELECT COUNT(m) FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "AND m.status = 'COMPLETED'")
    Long countCompletedMatchesByUserId(@Param("userId") Long userId);
}