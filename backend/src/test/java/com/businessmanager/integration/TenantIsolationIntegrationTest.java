package com.businessmanager.integration;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class TenantIsolationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url",
                postgres::getJdbcUrl);

        registry.add("spring.datasource.username",
                postgres::getUsername);

        registry.add("spring.datasource.password",
                postgres::getPassword);

        registry.add("spring.jpa.hibernate.ddl-auto",
                () -> "create-drop");

        registry.add("app.jwt.secret",
                () -> "integration-test-secret-key-1234567890");

        registry.add("app.jwt.access-token-expiration-ms",
                () -> 600_000L);

        registry.add("app.jwt.refresh-token-expiration-ms",
                () -> 3_600_000L);
    }

    @Test
    void shouldIsolateProductsBetweenTenants()
            throws Exception {

        String tokenA = register("Entreprise A");
        String tokenB = register("Entreprise B");

        String productBody = """
            {
                "name": "Produit A",
                "sku": "TEST-A-001",
                "sellingPrice": 100,
                "purchasePrice": 70,
                "currentStock": 20,
                "minimumStock": 5
            }
            """;

        // Création du produit par l'entreprise A
        String response = mockMvc.perform(
                post("/api/products")
                    .header("Authorization", "Bearer " + tokenA)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(productBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String productId = objectMapper.readTree(response)
                .path("data")
                .path("id")
                .asText();

        // L'entreprise A peut consulter son produit
        mockMvc.perform(
                get("/api/products/" + productId)
                    .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name")
                    .value("Produit A"));

        // L'entreprise B ne peut pas consulter le produit A
        mockMvc.perform(
                get("/api/products/" + productId)
                    .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                    .value("Produit introuvable"));

        // L'entreprise B ne peut pas supprimer le produit A
        mockMvc.perform(
                delete("/api/products/" + productId)
                    .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isBadRequest());

        // Le produit existe toujours chez A
        mockMvc.perform(
                get("/api/products/" + productId)
                    .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
    }

    private String register(String businessName)
            throws Exception {

        String body = """
            {
                "firstName": "Test",
                "lastName": "Owner",
                "email": "%s@example.com",
                "password": "Test@12345",
                "businessName": "%s"
            }
            """.formatted(UUID.randomUUID(), businessName);

        String response = mockMvc.perform(
                post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("accessToken")
                .asText();
    }
}