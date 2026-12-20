package com.businessmanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-ms}") long accessExpirationMs,
            @Value("${app.jwt.refresh-token-expiration-ms}") long refreshExpirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(
        UUID userId,
        String email,
        String role,
        UUID tenantId) {

     return buildToken(Map.of(
        "role", role,
        "tenantId", tenantId == null ? "" : tenantId.toString(),
        "tokenType", "ACCESS"
    ), userId.toString(), email, accessExpirationMs);
    }

    public String generateRefreshToken(UUID userId, String email) {

     return buildToken(
        Map.of("tokenType", "REFRESH"),
        userId.toString(),
        email,
        refreshExpirationMs
     );
    }

    private String buildToken(Map<String, Object> claims, String subject, String email, long ttlMs) {
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer("agadir-business-manager")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMs))
                .signWith(signingKey)
                .compact();
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parse(token));
    }

    public Claims parse(String token) {
    return Jwts.parser()
            .verifyWith(signingKey)
            .requireIssuer("agadir-business-manager")
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
    public Claims parseAccessToken(String token) {

       Claims claims = parse(token);

        if (!"ACCESS".equals(claims.get("tokenType", String.class))
            || claims.getSubject() == null
            || claims.getExpiration() == null) {

          throw new io.jsonwebtoken.JwtException(
            "Access token invalide"
         );
        }

        return claims;
    }

    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public long getAccessExpirationMs() {
        return accessExpirationMs;
    }
}