package com.taskmanager.application.dto;

public record AuthResponse(
        String accessToken,
        String username,
        String message
) {
    public static AuthResponse success(String accessToken, String username) {
        return new AuthResponse(accessToken, username, "Authentication successful");
    }

    public static AuthResponse registered(String username) {
        return new AuthResponse(null, username, "User registered successfully");
    }
}
