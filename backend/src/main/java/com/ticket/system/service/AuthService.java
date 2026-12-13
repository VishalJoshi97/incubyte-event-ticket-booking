
package com.ticket.system.service;

import com.ticket.system.dto.auth.request.LoginRequest;
import com.ticket.system.dto.auth.request.RegisterRequest;
import com.ticket.system.dto.auth.response.JwtResponse;
import com.ticket.system.enums.Role;
import com.ticket.system.exception.user.EmailAlreadyExistsException;
import com.ticket.system.exception.user.InvalidCredentialsException;
import com.ticket.system.exception.user.UsernameAlreadyExistsException;
import com.ticket.system.model.User;
import com.ticket.system.repository.UserRepository;
import com.ticket.system.security.CustomUserDetails;
import com.ticket.system.security.JwtUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // Register a new user
    @Transactional
    public void register(RegisterRequest request) {
        normalize(request);
        validateRegistration(request);

        User user = createUser(request, Role.ROLE_USER);
        userRepository.save(user);
    }

    // Create an admin account for controlled provisioning
    @Transactional
    public void createAdmin(RegisterRequest request) {
        normalize(request);
        validateRegistration(request);

        User admin = createUser(request, Role.ROLE_ADMIN);
        userRepository.save(admin);
    }

    // Authenticate user and generate JWT
    public JwtResponse login(LoginRequest request) {

        String identifier = request.getEmail().trim();

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                identifier,
                                request.getPassword()
                        )
                );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        CustomUserDetails principal =
                (CustomUserDetails) authentication.getPrincipal();

        String token = jwtUtil.generateToken(principal);

        // Adjust this constructor to match your JwtResponse DTO.
        return new JwtResponse(
                token,
                principal.getId(),
                principal.getUsername(),
                principal.getEmail(),
                principal.getRole()
        );
    }

    // Normalize registration inputs
    private void normalize(RegisterRequest request) {
        request.setUsername(request.getUsername().trim());
        request.setEmail(
                request.getEmail().trim().toLowerCase(Locale.ROOT)
        );
    }

    // Check for duplicate username and email
    private void validateRegistration(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException(
                    "Username is already taken."
            );
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email is already registered."
            );
        }
    }

    // Build user entity
    private User createUser(RegisterRequest request, Role role) {

        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();
    }
}
