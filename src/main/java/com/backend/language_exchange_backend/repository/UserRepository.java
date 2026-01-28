package com.backend.language_exchange_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.User;

/**
 * Repository for User entity operations
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if username exists
     */
    Boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     */
    Boolean existsByEmail(String email);
    
    /**
     * Find users by status
     */
    List<User> findByStatus(User.UserStatus status);
    
    /**
     * Find compatible users for matching
     * - User's native language matches the search's learning language
     * - User's learning language matches the search's native language
     * - User is in SEARCHING status
     * - User is active and not the current user
     */
    @Query("SELECT u FROM User u WHERE u.nativeLanguage = :learningLanguage " +
           "AND u.learningLanguage = :nativeLanguage " +
           "AND u.status = 'SEARCHING' " +
           "AND u.id != :userId " +
           "AND u.isActive = true " +
           "ORDER BY u.lastActiveAt DESC")
    List<User> findCompatibleUsers(@Param("nativeLanguage") String nativeLanguage,
                                    @Param("learningLanguage") String learningLanguage,
                                    @Param("userId") Long userId);
    
    /**
     * Find all active searching users
     */
    @Query("SELECT u FROM User u WHERE u.status = 'SEARCHING' AND u.isActive = true")
    List<User> findAllSearchingUsers();
}