package com.votaciones.api.dto;

public class AuthResponse {

    private String token;
    private String email;
    private String role;
    private String voterId;

    public AuthResponse(String token, String email, String role, String voterId) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.voterId = voterId;
    }

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getVoterId() {
        return voterId;
    }
}