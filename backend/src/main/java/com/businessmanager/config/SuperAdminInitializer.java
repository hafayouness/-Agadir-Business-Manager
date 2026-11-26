package com.businessmanager.config;

import com.businessmanager.entity.Role;
import com.businessmanager.entity.User;
import com.businessmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String adminEmail = "superadmin@agadirbm.ma";
        String adminPassword = "SuperAdmin@2025!";

        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            log.info("✅ Le compte SUPER_ADMIN existe déjà.");
            return;
        }

        User superAdmin = User.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .firstName("Super")
                .lastName("Admin")
                .role(Role.SUPER_ADMIN)
                .tenant(null)
                .enabled(true)
                .build();

        userRepository.save(superAdmin);
        
        log.warn("🚀 SUPER_ADMIN créé : {} / {}", adminEmail, adminPassword);
    }
}