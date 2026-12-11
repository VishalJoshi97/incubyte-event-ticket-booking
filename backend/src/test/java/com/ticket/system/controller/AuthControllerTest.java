
package com.ticket.system.controller;

import com.ticket.system.dto.auth.request.LoginRequest;
import com.ticket.system.dto.auth.request.RegisterRequest;
import com.ticket.system.dto.auth.response.JwtResponse;
import com.ticket.system.enums.Role;
import com.ticket.system.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

class AuthControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    @Test
    void register_returnsCreatedAndDelegatesRequest() {
        RegisterRequest request = new RegisterRequest(
                "john",
                "john@example.com",
                "password123"
        );

        ResponseEntity<Void> response = authController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());

        verify(authService).register(request);
        verifyNoMoreInteractions(authService);
    }

    @Test
    void register_doesNotReturnResponseBody() {
        RegisterRequest request = new RegisterRequest(
                "john",
                "john@example.com",
                "password123"
        );

        ResponseEntity<Void> response = authController.register(request);

        assertNull(response.getBody());
    }

    @Test
    void register_propagatesServiceException() {
        RegisterRequest request = new RegisterRequest(
                "john",
                "john@example.com",
                "password123"
        );

        doThrow(new IllegalArgumentException("Email already exists"))
                .when(authService)
                .register(request);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authController.register(request)
        );

        assertEquals("Email already exists", exception.getMessage());
        verify(authService).register(request);
    }

    @Test
    void login_returnsServiceResponseAndDelegatesRequest() {
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );

        JwtResponse expected = createJwtResponse();

        when(authService.login(request)).thenReturn(expected);

        ResponseEntity<JwtResponse> response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());

        verify(authService).login(request);
        verifyNoMoreInteractions(authService);
    }

    @Test
    void login_returnsExactJwtToken() {
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );

        JwtResponse expected = createJwtResponse();

        when(authService.login(request)).thenReturn(expected);

        ResponseEntity<JwtResponse> response = authController.login(request);

        assertEquals("test-jwt-token", response.getBody().getToken());
    }

    @Test
    void login_returnsCorrectUserDetails() {
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );

        JwtResponse expected = createJwtResponse();

        when(authService.login(request)).thenReturn(expected);

        ResponseEntity<JwtResponse> response = authController.login(request);

        JwtResponse actual = response.getBody();

        assertEquals(1L, actual.getId());
        assertEquals("john", actual.getUsername());
        assertEquals("john@example.com", actual.getEmail());
        assertEquals(Role.ROLE_USER, actual.getRole());
    }

    @Test
    void login_propagatesAuthenticationException() {
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "wrongpassword"
        );

        when(authService.login(request))
                .thenThrow(new IllegalArgumentException("Invalid credentials"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authController.login(request)
        );

        assertEquals("Invalid credentials", exception.getMessage());
        verify(authService).login(request);
    }

    @Test
    void register_doesNotCallLoginService() {
        RegisterRequest request = new RegisterRequest(
                "john",
                "john@example.com",
                "password123"
        );

        authController.register(request);

        verify(authService).register(request);
    }

    @Test
    void login_doesNotCallRegisterService() {
        LoginRequest request = new LoginRequest(
                "john@example.com",
                "password123"
        );

        when(authService.login(request)).thenReturn(createJwtResponse());

        authController.login(request);

        verify(authService).login(request);
    }

    private JwtResponse createJwtResponse() {
        return JwtResponse.builder()
                .token("test-jwt-token")
                .id(1L)
                .username("john")
                .email("john@example.com")
                .role(Role.ROLE_USER)
                .build();
    }
}
