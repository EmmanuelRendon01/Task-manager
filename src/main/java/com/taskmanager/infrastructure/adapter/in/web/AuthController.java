package com.taskmanager.infrastructure.adapter.in.web;

import com.taskmanager.application.dto.AuthResponse;
import com.taskmanager.application.dto.LoginRequest;
import com.taskmanager.application.dto.RegisterRequest;
import com.taskmanager.application.port.in.LoginUserUseCase;
import com.taskmanager.application.port.in.RegisterUserUseCase;
import com.taskmanager.domain.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user authentication operations.
 * Handles user registration and login endpoints.
 * These endpoints are public and do not require authentication.
 
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    /**
     * Constructs the AuthController with required use cases.
     *
     * @param registerUserUseCase use case for user registration
     * @param loginUserUseCase    use case for user authentication
     */
    public AuthController(RegisterUserUseCase registerUserUseCase, LoginUserUseCase loginUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
    }

    /**
     * Registers a new user in the system.
     *
     * @param request the registration request containing username, email and password
     * @return ResponseEntity with the created user information
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        var command = new RegisterUserUseCase.RegisterUserCommand(
                request.username(),
                request.email(),
                request.password()
        );

        User user = registerUserUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AuthResponse.registered(user.getUsername()));
    }

    /**
     * Authenticates a user and generates a JWT token.
     *
     * @param request the login request containing email and password
     * @return ResponseEntity with the JWT access token and username
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates a user and returns a JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        var command = new LoginUserUseCase.LoginCommand(
                request.email(),
                request.password()
        );

        var result = loginUserUseCase.execute(command);

        return ResponseEntity.ok(AuthResponse.success(result.accessToken(), result.username()));
    }
}
