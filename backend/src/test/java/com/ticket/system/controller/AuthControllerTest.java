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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        RegisterRequest request = new RegisterRequest("john", "john@example.com", "password123");

        ResponseEntity<Void> response = authController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(authService).register(request);
    }

    @Test
    void login_returnsServiceResponseAndDelegatesRequest() {
        LoginRequest request = new LoginRequest("john@example.com", "password123");
        JwtResponse expected = JwtResponse.builder()
                .token("test-jwt-token")
                .id(1L)
                .username("john")
                .email("john@example.com")
                .role(Role.ROLE_USER)
                .build();
        when(authService.login(request)).thenReturn(expected);

        ResponseEntity<JwtResponse> response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(authService).login(request);
    }
}
