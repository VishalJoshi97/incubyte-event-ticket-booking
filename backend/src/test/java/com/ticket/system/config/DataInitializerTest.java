package com.ticket.system.config;

import com.ticket.system.enums.Role;
import com.ticket.system.model.User;
import com.ticket.system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataInitializer dataInitializer;

    private static final String USERNAME = "admin";
    private static final String EMAIL = "admin@example.com";
    private static final String PASSWORD = "secure-password";

    @BeforeEach
    void setUp() throws Exception {
        setField("adminUsername", USERNAME);
        setField("adminEmail", EMAIL);
        setField("adminPassword", PASSWORD);
    }

    private void setField(String fieldName, String value)
            throws Exception {

        Field field =
                DataInitializer.class.getDeclaredField(fieldName);

        field.setAccessible(true);
        field.set(dataInitializer, value);
    }

    // 1. Create admin when no existing account exists

    @Test
    void shouldCreateAdminWhenNoAdminExists() throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(false);

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn("encoded-password");

        dataInitializer.run();

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedAdmin = captor.getValue();

        assertThat(savedAdmin.getUsername()).isEqualTo(USERNAME);
        assertThat(savedAdmin.getEmail()).isEqualTo(EMAIL);
        assertThat(savedAdmin.getPassword())
                .isEqualTo("encoded-password");
        assertThat(savedAdmin.getRole()).isEqualTo(Role.ROLE_ADMIN);
    }

    // 2. Verify admin role assignment

    @Test
    void shouldAssignAdminRole() throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(false);

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn("encoded-password");

        dataInitializer.run();

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        assertThat(captor.getValue().getRole())
                .isEqualTo(Role.ROLE_ADMIN);
    }

    // 3. Verify password encoding

    @Test
    void shouldEncodeAdminPassword() throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(false);

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn("encoded-password");

        dataInitializer.run();

        verify(passwordEncoder).encode(PASSWORD);
    }

    // 4. Skip when username already exists

    @Test
    void shouldSkipWhenUsernameAlreadyExists() throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(true);

        dataInitializer.run();

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    // 5. Skip when email already exists

    @Test
    void shouldSkipWhenEmailAlreadyExists() throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(false);

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(true);

        dataInitializer.run();

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    // 6. Verify both duplicate checks before saving

    @Test
    void shouldCheckUsernameAndEmailBeforeSaving()
            throws Exception {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(false);

        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn("encoded-password");

        dataInitializer.run();

        verify(userRepository).existsByUsername(USERNAME);
        verify(userRepository).existsByEmail(EMAIL);
        verify(userRepository).save(any(User.class));
    }
}
