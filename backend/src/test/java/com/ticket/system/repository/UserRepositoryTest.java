
package com.ticket.system.repository;

import com.ticket.system.enums.Role;
import com.ticket.system.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("vishal")
                .email("vishal@example.com")
                .password("hashed-password")
                .role(Role.ROLE_USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldSaveAndRetrieveUser() {
        User savedUser = userRepository.saveAndFlush(testUser);

        Optional<User> foundUser =
                userRepository.findById(savedUser.getId());

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("vishal");
        assertThat(foundUser.get().getEmail())
                .isEqualTo("vishal@example.com");
    }

    @Test
    void shouldFindUserByEmail() {
        userRepository.saveAndFlush(testUser);

        Optional<User> foundUser =
                userRepository.findByEmail("vishal@example.com");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("vishal");
    }

    @Test
    void shouldFindUserByUsername() {
        userRepository.saveAndFlush(testUser);

        Optional<User> foundUser =
                userRepository.findByUsername("vishal");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail())
                .isEqualTo("vishal@example.com");
    }

    @Test
    void shouldFindUserByEmailOrUsername() {
        userRepository.saveAndFlush(testUser);

        Optional<User> foundByEmail =
                userRepository.findByEmailOrUsername(
                        "vishal@example.com", "unknown"
                );

        Optional<User> foundByUsername =
                userRepository.findByEmailOrUsername(
                        "unknown@example.com", "vishal"
                );

        assertThat(foundByEmail).isPresent();
        assertThat(foundByUsername).isPresent();
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        userRepository.saveAndFlush(testUser);

        assertThat(userRepository.existsByEmail("vishal@example.com"))
                .isTrue();
    }

    @Test
    void shouldReturnTrueWhenUsernameExists() {
        userRepository.saveAndFlush(testUser);

        assertThat(userRepository.existsByUsername("vishal"))
                .isTrue();
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {
        Optional<User> foundUser =
                userRepository.findByEmail("missing@example.com");

        assertThat(foundUser).isEmpty();
    }
}
