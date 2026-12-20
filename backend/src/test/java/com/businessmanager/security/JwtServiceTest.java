package com.businessmanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.ExpiredJwtException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // Clé fictive réservée aux tests
    private static final String SECRET =
            "test-secret-key-for-unit-testing-123456789";

    private JwtService jwtService;

    private UUID userId;
    private UUID tenantId;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(
                SECRET,
                60_000L,
                300_000L
        );

        userId = UUID.randomUUID();
        tenantId = UUID.randomUUID();
    }

    @Test
    void shouldAcceptValidAccessToken() {

        String token = generateAccessToken(jwtService);

        Claims claims = jwtService.parseAccessToken(token);

        assertEquals(userId.toString(), claims.getSubject());

        assertEquals(
                tenantId.toString(),
                claims.get("tenantId", String.class)
        );

        assertEquals(
                "ACCESS",
                claims.get("tokenType", String.class)
        );
    }

    @Test
    void shouldRejectRefreshToken() {

        String refreshToken = jwtService.generateRefreshToken(
                userId, "test@example.com"
        );

        assertThrows(
                JwtException.class,
                () -> jwtService.parseAccessToken(refreshToken)
        );
    }

    @Test
    void shouldRejectInvalidToken() {

        assertThrows(
                JwtException.class,
                () -> jwtService.parseAccessToken("invalid-token")
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        JwtService expiredJwtService = new JwtService(
                SECRET,
                -60_000L,
                300_000L
        );

        String token = generateAccessToken(expiredJwtService);

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.parseAccessToken(token)
        );
    }

    @Test
    void shouldRejectTokenSignedWithAnotherKey() {

        JwtService anotherJwtService = new JwtService(
                "another-test-secret-key-987654321",
                60_000L,
                300_000L
        );

        String token = generateAccessToken(anotherJwtService);

        assertThrows(
                JwtException.class,
                () -> jwtService.parseAccessToken(token)
        );
    }

    private String generateAccessToken(JwtService service) {

        return service.generateAccessToken(
                userId,
                "test@example.com",
                "BUSINESS_OWNER",
                tenantId
        );
    }
}