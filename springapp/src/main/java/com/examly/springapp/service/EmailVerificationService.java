package com.examly.springapp.service;

import java.security.SecureRandom;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.examly.springapp.exceptions.OtpException;

/**
 * Service responsible for handling email-based OTP verification.
 * Supports OTP generation, sending, validation, and lifecycle management.
 */
@Service
public class EmailVerificationService {

    @Autowired
    private EmailService emailService;

    // In-memory store for OTPs mapped by email
    private final ConcurrentHashMap<String, OtpData> verificationCodes = new ConcurrentHashMap<>();

    // Secure random number generator for OTP
    private final SecureRandom secureRandom = new SecureRandom();

    // OTP validity duration in milliseconds (e.g., 1 minute)
    private static final long OTP_VALIDITY_DURATION = 60 * 1000;

    /**
     * Generates a 6-digit OTP using secure random.
     *
     * @return OTP as a string
     */
    public String generateVerificationCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    /**
     * Sends a verification code to the specified email.
     * Stores the OTP and timestamp in memory.
     *
     * @param email Recipient's email address
     */
    public void sendVerificationCode(String email) {
        String code = generateVerificationCode();
        long timestamp = System.currentTimeMillis();
        verificationCodes.put(email, new OtpData(code, timestamp));

        emailService.sendEmail(
                email,
                "Verification Code",
                "Please use the following code to complete your login: " + code +
                        "\nNote: OTP will expire in 1 minute."
        );
    }

    /**
     * Verifies the OTP entered by the user.
     *
     * @param email            Email associated with the OTP
     * @param userEnteredCode  Code entered by the user
     * @return true if OTP is valid and not expired, false otherwise
     */
    public boolean verifyCode(String email, String userEnteredCode) {
        OtpData data = verificationCodes.get(email);
        if (data == null) return false;

        long currentTime = System.currentTimeMillis();
        boolean isExpired = currentTime - data.timestamp > OTP_VALIDITY_DURATION;

        return !isExpired && data.code.equals(userEnteredCode);
    }

    /**
     * Resends a new OTP if the previous one has expired.
     *
     * @param email Email to resend the OTP to
     * @throws OtpException if the existing OTP is still valid
     */
    public void resendVerificationCode(String email) {
        OtpData existing = verificationCodes.get(email);
        long currentTime = System.currentTimeMillis();

        if (existing != null) {
            boolean isExpired = currentTime - existing.timestamp > OTP_VALIDITY_DURATION;
            if (!isExpired) {
                throw new OtpException("OTP is still valid. Please wait until it expires.");
            }
            verificationCodes.remove(email);
        }

        sendVerificationCode(email);
    }

    /**
     * Clears the OTP associated with the given email.
     * Typically called after successful verification.
     *
     * @param email Email whose OTP should be cleared
     */
    public void clearCode(String email) {
        verificationCodes.remove(email);
    }

    /**
     * Internal class to store OTP and its timestamp.
     */
    static class OtpData {
        String code;
        long timestamp;

        OtpData(String code, long timestamp) {
            this.code = code;
            this.timestamp = timestamp;
        }
    }
}
