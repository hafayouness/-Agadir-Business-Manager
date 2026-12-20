package com.businessmanager.security;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import jakarta.servlet.FilterChain;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    private JwtService jwtService;
    private JwtAuthenticationFilter jwtFilter;

    private UUID userId;
    private UUID tenantId;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(
                "test-secret-key-for-unit-testing-123456789",
                60_000L,
                300_000L
        );

        jwtFilter = new JwtAuthenticationFilter(
                jwtService,
                userDetailsService
        );

        userId = UUID.randomUUID();
        tenantId = UUID.randomUUID();

        SecurityContextHolder.clearContext();
        TenantContext.clear();
    }

    @AfterEach
    void tearDown() {

        SecurityContextHolder.clearContext();
        TenantContext.clear();
    }

    @Test
    void shouldAuthenticateValidUser() throws Exception {

        var request = createRequest(generateToken());
        var response = new MockHttpServletResponse();

        when(userDetailsService.loadJwtAccount(userId))
                .thenReturn(createAccount(tenantId));

        doAnswer(invocation -> {

            assertEquals(
                    tenantId,
                    TenantContext.getTenantId()
            );

            var auth = SecurityContextHolder.getContext()
                    .getAuthentication();

            assertNotNull(auth);
            assertTrue(auth.isAuthenticated());

            return null;

        }).when(filterChain).doFilter(request, response);

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);

        assertNull(TenantContext.getTenantId());
    }

    @Test
    void shouldRejectDisabledUser() throws Exception {

        var request = createRequest(generateToken());
        var response = new MockHttpServletResponse();

        when(userDetailsService.loadJwtAccount(userId))
                .thenThrow(
                    new DisabledException("Compte désactivé")
                );

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);
    }

    @Test
    void shouldRejectWrongTenant() throws Exception {

        var request = createRequest(generateToken());
        var response = new MockHttpServletResponse();

        UUID anotherTenant = UUID.randomUUID();

        when(userDetailsService.loadJwtAccount(userId))
                .thenReturn(createAccount(anotherTenant));

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain);

        assertNull(TenantContext.getTenantId());
    }

    @Test
    void shouldRejectRefreshToken() throws Exception {

        String refreshToken = jwtService.generateRefreshToken(
                userId, "test@example.com"
        );

        var request = createRequest(refreshToken);
        var response = new MockHttpServletResponse();

        jwtFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(filterChain, userDetailsService);
    }

    private String generateToken() {

        return jwtService.generateAccessToken(
                userId,
                "test@example.com",
                "BUSINESS_OWNER",
                tenantId
        );
    }

    private MockHttpServletRequest createRequest(String token) {

        var request = new MockHttpServletRequest(
                "GET", "/api/products"
        );

        request.addHeader(
                "Authorization", "Bearer " + token
        );

        return request;
    }

    private CustomUserDetailsService.JwtAccount createAccount(
            UUID accountTenantId) {

        var user = User.withUsername("test@example.com")
                .password("unused-test-password")
                .roles("BUSINESS_OWNER")
                .build();

        return new CustomUserDetailsService.JwtAccount(
                user,
                accountTenantId.toString()
        );
    }
}