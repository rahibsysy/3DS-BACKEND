package com.sg.threedsecure.webauth.model.dto;

import java.math.BigDecimal;

public class AuthResponse {
    private String paresId;
    private String merchantId;
    private BigDecimal amount;
    private String currency;
    private String maskedCardNumber;
    private String bankName;
    private String transactionDate;
    private String canal;
    private boolean oobAvailable;
    private String method; // "E" for Email, "S" for SMS
    private String status;

    public AuthResponse() {
    }

    public AuthResponse(String paresId,
                        String merchantId,
                        BigDecimal amount,
                        String currency,
                        String maskedCardNumber,
                        String bankName,
                        String transactionDate,
                        String canal,
                        boolean oobAvailable,
                        String method,
                        String status) {
        this.paresId = paresId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.currency = currency;
        this.maskedCardNumber = maskedCardNumber;
        this.bankName = bankName;
        this.transactionDate = transactionDate;
        this.canal = canal;
        this.oobAvailable = oobAvailable;
        this.method = method;
        this.status = status;
    }

    public String getParesId() {
        return paresId;
    }

    public void setParesId(String paresId) {
        this.paresId = paresId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public boolean isOobAvailable() {
        return oobAvailable;
    }

    public void setOobAvailable(boolean oobAvailable) {
        this.oobAvailable = oobAvailable;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
