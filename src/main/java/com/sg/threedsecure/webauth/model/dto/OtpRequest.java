package com.sg.threedsecure.webauth.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class OtpRequest {
    @NotBlank(message = "PARES ID is required")
    private String paresId;

    @NotBlank(message = "OTP Code is required")
    @Pattern(regexp = "^\\d{6}$", message = "OTP must be 6 digits")
    private String otpCode;

    @NotBlank(message = "Method is required")
    private String method; // "E" for Email, "S" for SMS

    @NotBlank(message = "Canal is required")
    private String canal;

    public OtpRequest() {
    }

    public OtpRequest(String paresId, String otpCode, String method, String canal) {
        this.paresId = paresId;
        this.otpCode = otpCode;
        this.method = method;
        this.canal = canal;
    }

    public String getParesId() {
        return paresId;
    }

    public void setParesId(String paresId) {
        this.paresId = paresId;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }
}
