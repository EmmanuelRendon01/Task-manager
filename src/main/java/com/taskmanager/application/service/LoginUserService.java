package com.taskmanager.application.service;

import com.taskmanager.application.port.in.LoginUserUseCase;
import com.taskmanager.application.port.out.JwtTokenPort;
import com.taskmanager.application.port.out.PasswordEncoderPort;
import com.taskmanager.application.port.out.UserRepositoryPort;
import com.taskmanager.domain.exception.InvalidCredentialsException;
import com.taskmanager.domain.model.User;

/**
 * Service implementation for user login.
 */
public class LoginUserService implements LoginUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtTokenPort jwtTokenPort;

    public LoginUserService(UserRepositoryPort userRepository,
                            PasswordEncoderPort passwordEncoder,
                            JwtTokenPort jwtTokenPort) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenPort = jwtTokenPort;
    }

    @Override
    public LoginResult execute(LoginCommand command) {
        User user = userRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(command.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtTokenPort.generateToken(user.getId(), user.getEmail());

        return new LoginResult(token, user.getUsername());
    }
}
