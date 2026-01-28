package com.backend.language_exchange_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByEmail(String email);
    
    List<User> findByStatus(User.UserStatus status);
    
    @Query("SELECT u FROM User u WHERE u.nativeLanguage = :learningLanguage " +
           "AND u.learningLanguage = :nativeLanguage " +
           "AND u.status = 'SEARCHING' " +
           "AND u.id != :userId " +
           "AND u.isActive = true")
    List<User> findCompatibleUsers(@Param("nativeLanguage") String nativeLanguage,
                                    @Param("learningLanguage") String learningLanguage,
                                    @Param("userId") Long userId);
}