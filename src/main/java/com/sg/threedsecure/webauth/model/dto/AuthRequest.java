package com.sg.threedsecure.webauth.model.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthRequest {
    @NotBlank(message = "PARES ID is required")
    private String paresId;

    @NotBlank(message = "Canal is required")
    private String canal;

    @NotBlank(message = "Password is required")
    private String password;

    public AuthRequest() {
    }

    public AuthRequest(String paresId, String canal, String password) {
        this.paresId = paresId;
        this.canal = canal;
        this.password = password;
    }

    public String getParesId() {
        return paresId;
    }

    public void setParesId(String paresId) {
        this.paresId = paresId;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
