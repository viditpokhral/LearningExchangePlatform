package com.backend.language_exchange_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Conversation;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    Optional<Conversation> findByMatchId(Long matchId);
    
    @Query("SELECT c FROM Conversation c WHERE c.match.user1.id = :userId OR c.match.user2.id = :userId " +
           "ORDER BY c.createdAt DESC")
    List<Conversation> findConversationsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT AVG(c.durationSeconds) FROM Conversation c WHERE c.match.user1.id = :userId OR c.match.user2.id = :userId")
    Double findAverageConversationDurationByUserId(@Param("userId") Long userId);
}