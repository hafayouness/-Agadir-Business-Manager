package com.businessmanager.config;

import com.businessmanager.entity.Role;
import com.businessmanager.entity.User;
import com.businessmanager.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.super-admin",
    name = "enabled",
    havingValue = "true"
)
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.super-admin.email}")
    private String adminEmail;

    @Value("${app.super-admin.password}")
    private String adminPassword;

    @Value("${app.super-admin.rotate-password:false}")
    private boolean rotatePassword;

    @Override
    @Transactional
    public void run(String... args) {

        if (adminEmail.isBlank()
                || adminPassword.isBlank()
                || adminPassword.length() < 16
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                "Identifiants Super Admin invalides"
            );
        }

        var existingUser =
            userRepository.findByEmailIgnoreCase(adminEmail.trim());

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            if (user.getRole() != Role.SUPER_ADMIN
                    || user.getTenant() != null) {
                throw new IllegalStateException(
                    "Cet email appartient à un autre compte"
                );
            }

            if (rotatePassword) {
                user.setPassword(
                    passwordEncoder.encode(adminPassword)
                );

                userRepository.save(user);

                log.info("Mot de passe Super Admin renouvelé");
            } else {
                log.info("Le Super Admin existe déjà");
            }

            return;
        }

        User admin = User.builder()
                .email(adminEmail.trim())
                .password(passwordEncoder.encode(adminPassword))
                .firstName("Super")
                .lastName("Admin")
                .role(Role.SUPER_ADMIN)
                .tenant(null)
                .enabled(true)
                .build();

        userRepository.save(admin);

        log.info("Super Admin créé avec succès");
    }
}