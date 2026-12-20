package com.businessmanager.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
public class TenantFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Before("execution(* com.businessmanager.repository..*(..))")
    public void enableTenantFilter() {

        UUID tenantId = TenantContext.getTenantId();

        if (tenantId == null) {
            return;
        }

        Session session = entityManager.unwrap(Session.class);

        session.enableFilter("tenantFilter")
               .setParameter("tenantId", tenantId);
    }
}