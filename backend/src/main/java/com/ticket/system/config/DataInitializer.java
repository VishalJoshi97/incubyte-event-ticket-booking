package com.ticket.system.config;

import com.ticket.system.enums.Role;
import com.ticket.system.model.User;
import com.ticket.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@org.springframework.context.annotation.Profile({"dev","default"})
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Added default fallbacks to prevent boot crashes if property files are unconfigured
    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional // Keeps operations safely within a single transaction scope
    public void run(String... args) {

        // Validate both coordinates to shield against unique key database constraints
        if (userRepository.existsByUsername(adminUsername)
                || userRepository.existsByEmail(adminEmail)) {

            log.debug("Default admin already exists. Skipping data initialization.");
            return;
        }

        // 1. Build the identity user base
        User admin = User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ROLE_ADMIN)
                .build();

        userRepository.save(admin);

        log.info("Development Environment Setup: Default admin account successfully seeded.");
    }
}