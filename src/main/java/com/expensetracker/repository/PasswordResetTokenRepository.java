package com.expensetracker.repository;

import com.expensetracker.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Password Reset Token Repository
 * File: PasswordResetTokenRepository.java
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    Optional<PasswordResetToken> findByEmailAndIsUsedFalse(String email);
    
    @Query("SELECT t FROM PasswordResetToken t WHERE t.email = :email AND t.isUsed = false AND t.expiresAt > CURRENT_TIMESTAMP")
    Optional<PasswordResetToken> findValidToken(@Param("email") String email);
    
    @Query("DELETE FROM PasswordResetToken t WHERE t.expiresAt < CURRENT_TIMESTAMP AND t.isUsed = false")
    void deleteExpiredTokens();
    
    @Query("SELECT t FROM PasswordResetToken t WHERE t.expiresAt < CURRENT_TIMESTAMP AND t.isUsed = false")
    List<PasswordResetToken> findExpiredTokens();
}
