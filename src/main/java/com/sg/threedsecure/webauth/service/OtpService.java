package com.sg.threedsecure.webauth.service;

import com.sg.threedsecure.webauth.model.entity.OtpRecord;
import com.sg.threedsecure.webauth.repository.OtpRepository;
import com.sg.threedsecure.webauth.util.CryptoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private CryptoService cryptoService;

    private static final SecureRandom RNG = new SecureRandom();

    /**
     * Generate and send OTP (Email or SMS)
     */
    public String generateAndSendOtp(String recipient, String method, String canal) {
        log.info("Generating OTP for method={}, canal={}", method, canal);

        try {
            String otpCode = generateOtp();

            // Create OTP record
            OtpRecord otpRecord = new OtpRecord();
            otpRecord.setCardNumber(recipient);
            otpRecord.setOtpCode(otpCode);
            otpRecord.setMethod(method); // "E" for Email, "S" for SMS
            otpRecord.setCanal(canal);
            otpRecord.setUsed(false);
            otpRecord.setExpired(false);

            otpRepository.save(otpRecord);

            // Send OTP via email or SMS (mock implementation)
            if ("E".equals(method)) {
                sendOtpViaEmail(recipient, otpCode);
            } else if ("S".equals(method)) {
                sendOtpViaSms(recipient, otpCode);
            }

            // For demo: log the OTP clearly so frontend can parse/display it
            log.info("=== DEMO OTP GENERATED ===");
            log.info("Recipient: {}", recipient);
            log.info("OTP Code: {}", otpCode);
            log.info("Method: {}", method);
            log.info("===========================");

            log.info("OTP generated and sent successfully (demo mode)");
            return otpCode;

        } catch (Exception e) {
            log.error("Error generating OTP", e);
        }

        return null;
    }

    private String generateOtp() {
        int code = RNG.nextInt(900000) + 100000; // 6 digits, no leading zeros
        return String.valueOf(code);
    }

    /**
     * Verify OTP code
     */
    public boolean verifyOtp(String recipient, String otpCode, String method) {
        log.info("Verifying OTP for recipient and method={}", method);

        try {
            // Find OTP record
            Optional<OtpRecord> otpRecord = otpRepository.findFirstByCardNumberAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(recipient, otpCode);

            if (otpRecord.isPresent()) {
                OtpRecord otp = otpRecord.get();

                // Check if expired
                if (otp.isExpired() || LocalDateTime.now().isAfter(otp.getExpiresAt())) {
                    otp.setExpired(true);
                    otpRepository.save(otp);
                    log.warn("OTP expired");
                    return false;
                }

                // Check attempt count
                if (otp.getAttemptCount() >= 3) {
                    otp.setExpired(true);
                    otpRepository.save(otp);
                    log.warn("OTP attempt limit exceeded");
                    return false;
                }

                // Mark as used
                otp.setUsed(true);
                otp.setVerifiedAt(LocalDateTime.now());
                otpRepository.save(otp);

                log.info("OTP verified successfully");
                return true;
            } else {
                // Increment attempt count if OTP exists but doesn't match
                Optional<OtpRecord> existingOtp = otpRepository.findFirstByCardNumberAndMethodAndExpiredFalseOrderByCreatedAtDesc(recipient, method);
                if (existingOtp.isPresent()) {
                    OtpRecord otp = existingOtp.get();
                    otp.setAttemptCount(otp.getAttemptCount() + 1);
                    otpRepository.save(otp);
                }

                log.warn("Invalid OTP code");
                return false;
            }

        } catch (Exception e) {
            log.error("Error verifying OTP", e);
        }

        return false;
    }

    /**
     * Send OTP via Email
     */
    private void sendOtpViaEmail(String recipient, String otpCode) {
        // TODO: Implement email sending
        log.info("Sending OTP via email to: {}", recipient);
    }

    /**
     * Send OTP via SMS
     */
    private void sendOtpViaSms(String recipient, String otpCode) {
        // TODO: Implement SMS sending
        // For demo: log the OTP so it can be parsed/displayed
        log.info("=== SMS SENT TO {} ===", recipient);
        log.info("OTP Code: {}", otpCode);
        log.info("Message: Votre code de confirmation est: {}", otpCode);
        log.info("========================");
    }
}
