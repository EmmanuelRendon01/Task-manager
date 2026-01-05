package com.taskmanager.application.port.in;

import com.taskmanager.domain.model.User;

/**
 * Use case for registering a new user.
 */
public interface RegisterUserUseCase {

    User execute(RegisterUserCommand command);

    record RegisterUserCommand(String username, String email, String password) {
    }
}
