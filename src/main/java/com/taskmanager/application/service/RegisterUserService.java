package com.taskmanager.application.service;

import com.taskmanager.application.port.in.RegisterUserUseCase;
import com.taskmanager.application.port.out.PasswordEncoderPort;
import com.taskmanager.application.port.out.UserRepositoryPort;
import com.taskmanager.domain.exception.UserAlreadyExistsException;
import com.taskmanager.domain.model.User;

/**
 * Service implementation for user registration.
 */
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public RegisterUserService(UserRepositoryPort userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User execute(RegisterUserCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException("User with email " + command.email() + " already exists");
        }

        String encodedPassword = passwordEncoder.encode(command.password());
        User user = User.create(command.username(), command.email(), encodedPassword);

        return userRepository.save(user);
    }
}
