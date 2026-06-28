package com.expensetracker.repository;

import com.expensetracker.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * OTP Verification Repository
 * File: OtpVerificationRepository.java
 */
@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    
    Optional<OtpVerification> findByEmailAndOtpCode(String email, String otpCode);
    
    Optional<OtpVerification> findByEmailAndOtpTypeAndIsVerifiedFalse(
        String email,
        OtpVerification.OtpType otpType
    );
    
    List<OtpVerification> findByEmail(String email);
    
    @Query("SELECT o FROM OtpVerification o WHERE o.email = :email AND o.otpType = :otpType AND o.isVerified = false AND o.expiresAt > CURRENT_TIMESTAMP")
    Optional<OtpVerification> findValidOtp(
        @Param("email") String email,
        @Param("otpType") OtpVerification.OtpType otpType
    );
    
    @Query("DELETE FROM OtpVerification o WHERE o.expiresAt < CURRENT_TIMESTAMP AND o.isVerified = false")
    void deleteExpiredOtps();
    
    @Query("SELECT o FROM OtpVerification o WHERE o.expiresAt < CURRENT_TIMESTAMP AND o.isVerified = false")
    List<OtpVerification> findExpiredOtps();
}