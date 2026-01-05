package com.taskmanager.application.port.in;

/**
 * Use case for authenticating a user.
 */
public interface LoginUserUseCase {

    LoginResult execute(LoginCommand command);

    record LoginCommand(String email, String password) {
    }

    record LoginResult(String accessToken, String username) {
    }
}
