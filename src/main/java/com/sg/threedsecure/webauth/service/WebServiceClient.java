package com.sg.threedsecure.webauth.service;

import com.sg.threedsecure.webauth.model.dto.AuthResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class WebServiceClient {

    private static final Logger log = LoggerFactory.getLogger(WebServiceClient.class);

    public AuthResponse getTransactionDetails(String paresId, String canal) {
        log.info("Mocking transaction details for paresId={}, canal={}", paresId, canal);

        AuthResponse response = new AuthResponse();
        response.setParesId(paresId);
        response.setMerchantId("DEMO_MERCHANT");
        response.setAmount(new BigDecimal("123.45"));
        response.setCurrency("USD");
        response.setMaskedCardNumber("4111111111111111");
        response.setBankName("DEMO_BANK");
        response.setTransactionDate(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        response.setCanal(canal);
        response.setOobAvailable(true);
        response.setMethod("S");
        response.setStatus("PENDING");
        return response;
    }

    public boolean checkOobAvailability(String cardNumber, String bank) {
        log.info("Mocking OOB availability for card={}, bank={}", cardNumber, bank);
        return true;
    }

    public String pushOobAuthentication(String cardNumber, String bank, String canal) {
        log.info("Mocking OOB push for card={}, bank={}, canal={}", cardNumber, bank, canal);
        return "PUSH_SENT";
    }

    public boolean verifyOobStatus(String paresId) {
        log.info("Mocking OOB verification for paresId={}", paresId);
        return true;
    }
}
