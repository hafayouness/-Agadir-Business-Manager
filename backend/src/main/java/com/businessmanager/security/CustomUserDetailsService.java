package com.businessmanager.security;

import com.businessmanager.entity.User;
import com.businessmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.DisabledException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier)
            throws UsernameNotFoundException {

        User user;

        try {
            UUID userId = UUID.fromString(identifier);

            user = userRepository.findById(userId)
                    .orElseThrow(() ->
                        new UsernameNotFoundException(
                            "User not found: " + identifier));

        } catch (IllegalArgumentException e) {

            user = userRepository.findByEmailIgnoreCase(identifier)
                    .orElseThrow(() ->
                        new UsernameNotFoundException(
                            "User not found: " + identifier));
        }

        return toUserDetails(user);
    }

    // Informations nécessaires pour l'authentification JWT
    public record JwtAccount(
            UserDetails userDetails,
            String tenantId
    ) {}

    // Vérification de l'utilisateur et de son entreprise
    @Transactional(readOnly = true)
    public JwtAccount loadJwtAccount(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Utilisateur introuvable"));

        if (!user.isEnabled()) {
            throw new DisabledException("Compte désactivé");
        }

        var tenant = user.getTenant();

        if (tenant == null &&
                !"SUPER_ADMIN".equals(user.getRole().name())) {

            throw new DisabledException("Entreprise introuvable");
        }

        if (tenant != null && !tenant.isActive()) {
            throw new DisabledException("Entreprise désactivée");
        }

        String tenantId = tenant == null
                ? ""
                : tenant.getId().toString();

        return new JwtAccount(
                toUserDetails(user),
                tenantId
        );
    }

    // Conversion d'un User en UserDetails de Spring Security
    private UserDetails toUserDetails(User user) {

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(
                    new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name())))
                .disabled(!user.isEnabled())
                .build();
    }
}