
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private CustomUserDetails customUserDetails;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("vishal");
        registerRequest.setEmail("vishal@example.com");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("vishal@example.com");
        loginRequest.setPassword("password123");
    }

    // 1. Successful registration

    @Test
    void shouldRegisterUserSuccessfully() {

        when(userRepository.existsByUsername("vishal"))
                .thenReturn(false);

        when(userRepository.existsByEmail("vishal@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashed-password");

        authService.register(registerRequest);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getUsername()).isEqualTo("vishal");
        assertThat(savedUser.getEmail())
                .isEqualTo("vishal@example.com");
        assertThat(savedUser.getPassword())
                .isEqualTo("hashed-password");
        assertThat(savedUser.getRole()).isEqualTo(Role.ROLE_USER);

        verify(passwordEncoder).encode("password123");
    }

    // 2. Duplicate username

    @Test
    void shouldRejectDuplicateUsername() {

        when(userRepository.existsByUsername("vishal"))
                .thenReturn(true);

        assertThrows(
                UsernameAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(any());
    }

    // 3. Duplicate email

    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByUsername("vishal"))
                .thenReturn(false);

        when(userRepository.existsByEmail("vishal@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // 4. Normalize registration inputs

    @Test
    void shouldNormalizeUsernameAndEmail() {

        registerRequest.setUsername("  Vishal  ");
        registerRequest.setEmail("  VISHAL@EXAMPLE.COM  ");

        when(userRepository.existsByUsername("Vishal"))
                .thenReturn(false);

        when(userRepository.existsByEmail("vishal@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashed-password");

        authService.register(registerRequest);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertThat(userCaptor.getValue().getUsername())
                .isEqualTo("Vishal");

        assertThat(userCaptor.getValue().getEmail())
                .isEqualTo("vishal@example.com");
    }

    // 5. Successful login

    @Test
    void shouldLoginSuccessfullyAndGenerateJwt() {

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(customUserDetails);

        when(customUserDetails.getId()).thenReturn(1L);
        when(customUserDetails.getUsername()).thenReturn("vishal");
        when(customUserDetails.getEmail())
                .thenReturn("vishal@example.com");
        when(customUserDetails.getRole())
                .thenReturn(Role.ROLE_USER);

        when(jwtUtil.generateToken(customUserDetails))
                .thenReturn("mock-jwt-token");

        JwtResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("vishal");
        assertThat(response.getEmail())
                .isEqualTo("vishal@example.com");
        assertThat(response.getRole()).isEqualTo(Role.ROLE_USER);

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtUtil).generateToken(customUserDetails);
    }

    // 6. Invalid login credentials

    @Test
    void shouldRejectInvalidLoginCredentials() {

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(
                new BadCredentialsException("Invalid credentials")
        );

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(loginRequest)
        );
        assertThat(exception).hasMessage("Enter valid password.");

        verify(jwtUtil, never()).generateToken(any());
    }

    // 7. Create admin successfully

    @Test
    void shouldCreateAdminSuccessfully() {

        when(userRepository.existsByUsername("vishal"))
                .thenReturn(false);

        when(userRepository.existsByEmail("vishal@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashed-password");

        authService.createAdmin(registerRequest);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertThat(userCaptor.getValue().getRole())
                .isEqualTo(Role.ROLE_ADMIN);
    }
}
