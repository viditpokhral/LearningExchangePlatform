package com.backend.language_exchange_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Match;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    
    Optional<Match> findByRoomId(String roomId);
    
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "AND m.status = 'ACTIVE'")
    Optional<Match> findActiveMatchByUserId(@Param("userId") Long userId);
    
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "ORDER BY m.createdAt DESC")
    List<Match> findMatchHistoryByUserId(@Param("userId") Long userId);
    
    @Query("SELECT m FROM Match m WHERE (m.user1.id = :userId OR m.user2.id = :userId) " +
           "AND m.status = 'COMPLETED' " +
           "ORDER BY m.endedAt DESC")
    List<Match> findCompletedMatchesByUserId(@Param("userId") Long userId);
    
    List<Match> findByStatus(Match.MatchStatus status);
}