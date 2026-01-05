package com.taskmanager.infrastructure.security;

import com.taskmanager.application.port.out.CurrentUserPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Adapter implementation for retrieving the current authenticated user.
 * Extracts user ID from the Spring SecurityContext.

 */
@Component
public class CurrentUserAdapter implements CurrentUserPort {

    /**
     * {@inheritDoc}
     * Retrieves the current user ID from the SecurityContext.
     *
     * @return the UUID of the authenticated user
     * @throws IllegalStateException if no authenticated user is found
     */
    @Override
    public UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UUID userId) {
            return userId;
        }
        throw new IllegalStateException("No authenticated user found");
    }
}
