package com.businessmanager.service.impl;

import com.businessmanager.dto.request.LoginRequest;
import com.businessmanager.dto.request.RegisterRequest;
import com.businessmanager.dto.response.AuthResponse;
import com.businessmanager.entity.Role;
import com.businessmanager.entity.Tenant;
import com.businessmanager.entity.User;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.mapper.UserMapper;
import com.businessmanager.repository.TenantRepository;
import com.businessmanager.repository.UserRepository;
import com.businessmanager.security.JwtService;
import com.businessmanager.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT).trim();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email is already registered");
        }

        String slug = (request.businessName());
        if (tenantRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Tenant tenant = Tenant.builder()
                .name(request.businessName())
                .slug(slug)
                .active(true)
                .build();
        tenantRepository.save(tenant);

        User owner = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(Role.BUSINESS_OWNER)
                .tenant(tenant)
                .enabled(true)
                .build();
        userRepository.save(owner);

        return buildAuthResponse(owner);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String access = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(),
                user.getTenant() != null ? user.getTenant().getId() : null);
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        return new AuthResponse(access, refresh, "Bearer",
                jwtService.getAccessExpirationMs() / 1000, userMapper.toDto(user));
    }

    private String slugify(String input) {
        return input.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}