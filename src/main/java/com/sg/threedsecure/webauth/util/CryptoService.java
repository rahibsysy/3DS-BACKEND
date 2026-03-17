package com.sg.threedsecure.webauth.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class CryptoService {
    private final BCryptPasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom;

    public CryptoService() {
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generate a random salt
     */
    public String generateSalt() {
        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hash password with SHA256 and optional salt
     */
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * Hash password with salt using BCrypt
     */
    public String hashPasswordWithSalt(String password, String salt) {
        return passwordEncoder.encode(password + salt);
    }

    /**
     * Verify password matches hash
     */
    public boolean verifyPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    /**
     * Verify password with salt
     */
    public boolean verifyPasswordWithSalt(String rawPassword, String salt, String hashedPassword) {
        return passwordEncoder.matches(rawPassword + salt, hashedPassword);
    }

    /**
     * Generate random OTP code (6 digits)
     */
    public String generateOtpCode() {
        int otp = 100000 + secureRandom.nextInt(900000);
        return String.valueOf(otp);
    }

    /**
     * Generate random transaction ID
     */
    public String generateTransactionId() {
        long randomLong = secureRandom.nextLong();
        return Long.toString(Math.abs(randomLong));
    }
}
