package com.businessmanager.config;

import com.businessmanager.security.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class HibernateTenantConfig {

    @PersistenceContext
    private EntityManager entityManager;

    
    @Before("execution(* com.businessmanager.repository..*(..))")
    public void enableTenantFilter() {
        try {
            var tenantId = TenantContext.getTenantId();
            if (tenantId != null) {
                Session session = entityManager.unwrap(Session.class);
                session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);
            }
        } catch (Exception e) {
            // On ignore si pas de session active
        }
    }
}