package com.sg.threedsecure.webauth.util;

import org.springframework.stereotype.Component;

@Component
public class MaskingUtil {

    /**
     * Mask PAN (card number) - show only last 4 digits
     */
    public String maskPan(String pan) {
        if (pan == null || pan.length() <= 4) {
            return pan;
        }
        
        int maskLength = pan.length() - 4;
        StringBuilder masked = new StringBuilder();
        
        for (int i = 0; i < maskLength; i++) {
            masked.append("*");
        }
        
        masked.append(pan.substring(maskLength));
        return masked.toString();
    }

    /**
     * Mask email - show first 3 characters and domain
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        
        int atIndex = email.indexOf("@");
        if (atIndex <= 3) {
            return email;
        }
        
        String localPart = email.substring(0, 3);
        String maskPart = "*".repeat(atIndex - 3);
        String domain = email.substring(atIndex);
        
        return localPart + maskPart + domain;
    }

    /**
     * Mask phone number - show only last 4 digits
     */
    public String maskPhone(String phone) {
        if (phone == null || phone.length() <= 4) {
            return phone;
        }
        
        int maskLength = phone.length() - 4;
        StringBuilder masked = new StringBuilder();
        
        for (int i = 0; i < maskLength; i++) {
            masked.append("*");
        }
        
        masked.append(phone.substring(maskLength));
        return masked.toString();
    }

    /**
     * Mask any string with asterisks except specified length from end
     */
    public String maskString(String value, int showFromEnd) {
        if (value == null || value.length() <= showFromEnd) {
            return value;
        }
        
        int maskLength = value.length() - showFromEnd;
        StringBuilder masked = new StringBuilder();
        
        for (int i = 0; i < maskLength; i++) {
            masked.append("*");
        }
        
        masked.append(value.substring(maskLength));
        return masked.toString();
    }
}
