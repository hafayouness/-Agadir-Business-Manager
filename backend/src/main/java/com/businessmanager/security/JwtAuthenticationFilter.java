package com.businessmanager.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.JwtException;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

     private final JwtService jwtService;
     private final CustomUserDetailsService userDetailsService;

     @Override
     protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain chain)
        throws ServletException, IOException {

     TenantContext.clear();

     try {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            try {

                String token = header.substring(7);

                Claims claims = jwtService.parseAccessToken(token);

                UUID userId = UUID.fromString(claims.getSubject());

                var account = userDetailsService.loadJwtAccount(userId);

                String tenantId = claims.get("tenantId", String.class);

                if (!account.tenantId().equals(tenantId)) {
                    throw new JwtException("Tenant invalide");
                }

                if (!tenantId.isBlank()) {
                    TenantContext.setTenantId(UUID.fromString(tenantId));
                }

                var auth = new UsernamePasswordAuthenticationToken(
                    account.userDetails(),
                    null,
                    account.userDetails().getAuthorities()
                );

                auth.setDetails(
                    new WebAuthenticationDetailsSource()
                        .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(auth);

            } catch (JwtException |
                     AuthenticationException |
                     IllegalArgumentException e) {

                SecurityContextHolder.clearContext();

               response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
               response.setContentType("application/json");

              response.getWriter().write(
             "{\"message\":\"Token invalide ou expiré\"}"
              );

                return;
            }
        }

        chain.doFilter(request, response);

     } finally {
        TenantContext.clear();
     }
    }
}