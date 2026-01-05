package com.taskmanager.application.port.out;

import com.taskmanager.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Port for user persistence operations.
 */
public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
