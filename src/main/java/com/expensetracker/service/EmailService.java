package com.expensetracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.email.support}")
    private String supportEmail;
    
    public void sendPasswordResetOtp(String to, String userName, String otp) {
        log.info("Sending password reset OTP to: {}", to);
        
        String subject = "Password Reset - OTP Code";
        String body = String.format(
            "Dear %s,\n\n" +
            "Your OTP code for password reset is: %s\n" +
            "This code expires in 10 minutes.\n\n" +
            "If you didn't request this, please ignore this email.\n\n" +
            "Best regards,\nExpense Tracker Team",
            userName, otp
        );
        
        sendEmail(to, subject, body);
    }
    
    public void sendUsernameRecovery(String to, String userName, String username) {
        log.info("Sending username recovery to: {}", to);
        
        String subject = "Your Username Recovery";
        String body = String.format(
            "Dear %s,\n\n" +
            "Your username is: %s\n\n" +
            "If you didn't request this, please ignore this email.\n\n" +
            "Best regards,\nExpense Tracker Team",
            userName, username
        );
        
        sendEmail(to, subject, body);
    }
    
    public void sendVerificationEmail(String to, String userName, String verificationLink) {
        log.info("Sending verification email to: {}", to);
        
        String subject = "Email Verification";
        String body = String.format(
            "Dear %s,\n\n" +
            "Please verify your email by clicking the link below:\n" +
            "%s\n\n" +
            "Best regards,\nExpense Tracker Team",
            userName, verificationLink
        );
        
        sendEmail(to, subject, body);
    }
    
    public void sendMonthlyReport(String to, String userName, String reportContent) {
        log.info("Sending monthly report to: {}", to);
        
        String subject = "Your Monthly Expense Report";
        String body = String.format(
            "Dear %s,\n\n%s\n\nBest regards,\nExpense Tracker Team",
            userName, reportContent
        );
        
        sendEmail(to, subject, body);
    }
    
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
            throw new RuntimeException("Failed to send email");
        }
    }
}
