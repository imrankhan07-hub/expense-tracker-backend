package com.expensetracker.service;

import com.expensetracker.dto.request.*;
import com.expensetracker.dto.response.*;
import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Authentication Service
 * File: AuthenticationService.java
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final OtpVerificationRepository otpRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    
    // Register user
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering user: {}", request.getUsername());
        
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new InvalidRequestException("Passwords do not match");
        }
        
        if (!PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
            throw new InvalidRequestException("Password does not meet requirements");
        }
        
        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName())
            .phoneNumber(request.getPhoneNumber())
            .address(request.getAddress())
            .isActive(true)
            .build();
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getId());
        
        String token = jwtService.generateToken(savedUser);
        
        return AuthResponse.builder()
            .token(token)
            .userId(savedUser.getId())
            .username(savedUser.getUsername())
            .email(savedUser.getEmail())
            .fullName(savedUser.getFullName())
            .createdAt(savedUser.getCreatedAt())
            .build();
    }
    
    // Login user
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for: {}", request.getUsername());
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );
            
            User user = (User) authentication.getPrincipal();
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            String token = jwtService.generateToken(user);
            log.info("User logged in successfully: {}", user.getId());
            
            return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .build();
        } catch (Exception e) {
            log.error("Authentication failed for: {}", request.getUsername());
            throw new UnauthorizedException("Invalid credentials");
        }
    }
    
    // Forgot password - send OTP
    public OtpResponse forgotPassword(ForgotPasswordRequest request) {
        log.info("Forgot password request for: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Delete previous OTPs
        otpRepository.findByEmail(request.getEmail()).forEach(otp -> {
            if (!otp.getIsVerified()) {
                otpRepository.delete(otp);
            }
        });
        
        // Generate new OTP
        String otpCode = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);
        
        OtpVerification otp = OtpVerification.builder()
            .email(request.getEmail())
            .otpCode(otpCode)
            .otpType(OtpVerification.OtpType.PASSWORD_RESET)
            .expiresAt(expiresAt)
            .isVerified(false)
            .build();
        
        otpRepository.save(otp);
        
        // Send OTP via email
        emailService.sendPasswordResetOtp(user.getEmail(), user.getFullName(), otpCode);
        
        return OtpResponse.builder()
            .email(request.getEmail())
            .message("OTP sent to email")
            .expiresInMinutes(10)
            .sentAt(LocalDateTime.now())
            .build();
    }
    
    // Verify OTP and reset password
    public ApiResponse<String> resetPassword(ResetPasswordRequest request) {
        log.info("Reset password request for: {}", request.getEmail());
        
        OtpVerification otp = otpRepository.findByEmailAndOtpCode(request.getEmail(), request.getOtpCode())
            .orElseThrow(() -> new InvalidRequestException("Invalid OTP"));
        
        if (!otp.isValid()) {
            throw new InvalidRequestException("OTP expired");
        }
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new InvalidRequestException("Passwords do not match");
        }
        
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        otp.setIsVerified(true);
        otp.setVerifiedAt(LocalDateTime.now());
        
        userRepository.save(user);
        otpRepository.save(otp);
        
        log.info("Password reset successfully for: {}", request.getEmail());
        
        return ApiResponse.<String>builder()
            .success(true)
            .message("Password reset successfully")
            .data("You can now login with your new password")
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    // Username recovery
    public OtpResponse recoverUsername(UsernameRecoveryRequest request) {
        log.info("Username recovery request for: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        emailService.sendUsernameRecovery(user.getEmail(), user.getFullName(), user.getUsername());
        
        return OtpResponse.builder()
            .email(request.getEmail())
            .message("Username sent to email")
            .sentAt(LocalDateTime.now())
            .build();
    }
    
    // Generate OTP
    private String generateOtp() {
        return String.format("%06d", new java.util.Random().nextInt(999999));
    }
}