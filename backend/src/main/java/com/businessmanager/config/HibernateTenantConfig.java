package com.businessmanager.config;

import com.businessmanager.security.TenantContext;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

@Component
public class HibernateTenantConfig {

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
   
    // Méthode utilitaire pour activer le filtre sur la session courante
    public void applyFilter() {
        var tenantId = TenantContext.getTenantId();
        if (tenantId != null) {
            Session session = entityManager.unwrap(Session.class);
            session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);
        }
    }
}