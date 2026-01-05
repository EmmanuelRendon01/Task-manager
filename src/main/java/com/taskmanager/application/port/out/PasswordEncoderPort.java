package com.taskmanager.application.port.out;

import java.util.UUID;

/**
 * Port for password encoding operations.
 */
public interface PasswordEncoderPort {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
