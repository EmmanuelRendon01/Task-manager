package com.taskmanager.infrastructure.security;

import com.taskmanager.application.port.out.PasswordEncoderPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adapter implementation for password encoding operations.
 * Delegates to Spring Security's PasswordEncoder (BCrypt).
 
 */
@Component
public class PasswordEncoderAdapter implements PasswordEncoderPort {

    private final PasswordEncoder passwordEncoder;

    /**
     * Constructs the adapter with Spring's PasswordEncoder.
     *
     * @param passwordEncoder the Spring PasswordEncoder bean
     */
    public PasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * {@inheritDoc}
     * Encodes the raw password using BCrypt.
     */
    @Override
    public String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * {@inheritDoc}
     * Verifies if the raw password matches the encoded password.
     */
    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
