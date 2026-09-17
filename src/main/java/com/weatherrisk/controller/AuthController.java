package com.weatherrisk.controller;

import com.weatherrisk.dto.JwtResponseDTO;
import com.weatherrisk.dto.LoginRequestDTO;
import com.weatherrisk.dto.RegisterRequestDTO;
import com.weatherrisk.dto.UserInfoDTO;
import com.weatherrisk.entity.User;
import com.weatherrisk.entity.enums.Role;
import com.weatherrisk.repository.UserRepository;
import com.weatherrisk.security.JwtUtils;
import com.weatherrisk.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for User Authentication and Registration.
 *
 * Endpoints:
 * - POST /api/auth/login: Authenticates credentials, returns signed JWT token
 * - POST /api/auth/register: Registers new user with USER role (BCrypt hashed password)
 * - GET /api/auth/me: Returns current authenticated user's profile
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    /**
     * Authenticates user credentials and returns a signed JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> authenticateUser(@RequestBody LoginRequestDTO loginRequest) {
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            throw new IllegalArgumentException("Username and password must be provided");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername().trim(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            String roleStr = userDetails.getAuthorities().stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse("ROLE_USER")
                    .replace("ROLE_", "");

            log.info("User {} successfully authenticated with role {}", userDetails.getUsername(), roleStr);

            return ResponseEntity.ok(JwtResponseDTO.builder()
                    .token(jwt)
                    .type("Bearer")
                    .id(userDetails.getId())
                    .username(userDetails.getUsername())
                    .role(Role.valueOf(roleStr))
                    .build());

        } catch (BadCredentialsException ex) {
            log.warn("Failed login attempt for username: {}", loginRequest.getUsername());
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    /**
     * Registers a new standard user account (Role.USER).
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterRequestDTO signUpRequest) {
        if (signUpRequest == null || signUpRequest.getUsername() == null || signUpRequest.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        String username = signUpRequest.getUsername().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken");
        }

        if (signUpRequest.getConfirmPassword() != null &&
                !signUpRequest.getPassword().equals(signUpRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(signUpRequest.getPassword()))
                .role(Role.USER)
                .build();

        userRepository.save(user);
        log.info("Successfully registered new user: {}", username);

        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully!");
    }

    /**
     * Returns profile information for the currently authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String roleStr = userDetails.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse("ROLE_USER")
                .replace("ROLE_", "");

        return ResponseEntity.ok(UserInfoDTO.builder()
                .id(userDetails.getId())
                .username(userDetails.getUsername())
                .role(Role.valueOf(roleStr))
                .build());
    }
}
