package com.sg.threedsecure.webauth.controller;

import com.sg.threedsecure.webauth.service.OtpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/otp")
public class OtpController {

    private static final Logger log = LoggerFactory.getLogger(OtpController.class);

    @Autowired
    private OtpService otpService;

    /**
     * Send OTP endpoint
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> request) {
        String phoneNumber = request.get("phoneNumber");
        String email = request.get("email");
        String cardNumber = request.get("cardNumber");
        String method = request.get("method"); // "S" for SMS, "E" for Email

        String recipient = phoneNumber != null ? phoneNumber : (email != null ? email : cardNumber);

        log.info("Sending OTP to recipient: {}, method: {}", recipient, method);

        try {
            String otpCode = otpService.generateAndSendOtp(recipient, method, "0010"); // canal hardcoded

            Map<String, Object> response = new HashMap<>();
            if (otpCode != null) {
                response.put("success", true);
                response.put("message", "OTP sent successfully");
                // For demo: include the OTP in response so frontend can display it
                response.put("demoOtp", otpCode);
            } else {
                response.put("success", false);
                response.put("message", "Failed to send OTP");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error sending OTP", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Internal server error");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Verify OTP endpoint
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody Map<String, String> request) {
        String phoneNumber = request.get("phoneNumber");
        String email = request.get("email");
        String cardNumber = request.get("cardNumber");
        String otpCode = request.get("otpCode");
        String method = request.get("method");

        String recipient = phoneNumber != null ? phoneNumber : (email != null ? email : cardNumber);

        log.info("Verifying OTP for recipient: {}", recipient);

        try {
            boolean isValid = otpService.verifyOtp(recipient, otpCode, method);

            Map<String, Object> response = new HashMap<>();
            response.put("success", isValid);
            response.put("message", isValid ? "OTP verified successfully" : "Invalid OTP");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error verifying OTP", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Internal server error");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
