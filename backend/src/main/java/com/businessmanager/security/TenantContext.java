package com.businessmanager.security;

import java.util.UUID;

/**
 * Thread-local holder for the tenant of the currently authenticated user.
 * Repositories and services MUST always scope queries by this tenant.
 * NEVER trust a tenantId coming from the frontend.
 */
public final class TenantContext {

    private static final ThreadLocal<UUID> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {}

    public static void setTenantId(UUID tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static UUID getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static UUID requireTenantId() {
        UUID id = CURRENT_TENANT.get();
        if (id == null) {
            throw new IllegalStateException("No tenant in current security context");
        }
        return id;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}