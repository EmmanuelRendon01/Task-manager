package com.taskmanager.application.port.out;

import java.util.UUID;

/**
 * Port for JWT token operations.
 */
public interface JwtTokenPort {

    String generateToken(UUID userId, String email);

    UUID extractUserId(String token);

    String extractEmail(String token);

    boolean isTokenValid(String token);
}
