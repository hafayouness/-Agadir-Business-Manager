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
import org.springframework.test.web.servlet.ResultActions;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.super-admin.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class StockIntegrationTest {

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

    // TEST 1 : Isolation multi-tenant

    @Test
    void shouldIsolateStockBetweenTenants() throws Exception {

        String tokenA = register();
        String tokenB = register();

        String productId = createProduct(tokenA, 20);

        mockMvc.perform(
                get("/api/stock/movements")
                        .header("Authorization", "Bearer " + tokenA)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(
                get("/api/stock/movements")
                        .header("Authorization", "Bearer " + tokenB)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        mockMvc.perform(
                get("/api/stock/movements")
                        .param("productId", productId)
                        .header("Authorization", "Bearer " + tokenB)
        )
                .andExpect(status().isBadRequest());

        postJson(
                "/api/stock/adjustments",
                tokenB,
                Map.of(
                        "productId", productId,
                        "expectedStock", 20,
                        "countedStock", 5,
                        "reason", "Ajustement non autorisé"
                )
        )
                .andExpect(status().isBadRequest());

        assertStock(tokenA, productId, 20);
    }

    // TEST 2 : Ajustement et alerte

    @Test
    void shouldAdjustStockAndCreateAlert() throws Exception {

        String token = register();

        String productId = createProduct(token, 20);

        postJson(
                "/api/stock/adjustments",
                token,
                Map.of(
                        "productId", productId,
                        "expectedStock", 20,
                        "countedStock", 4,
                        "reason", "Produits endommagés"
                )
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(-16))
                .andExpect(jsonPath("$.data.stockBefore").value(20))
                .andExpect(jsonPath("$.data.stockAfter").value(4))
                .andExpect(jsonPath("$.data.type").value("ADJUSTMENT"));

        assertStock(token, productId, 4);

        mockMvc.perform(
                get("/api/stock/alerts")
                        .header("Authorization", "Bearer " + token)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].productId").value(productId))
                .andExpect(jsonPath("$.data[0].currentStock").value(4));

        assertMovementCount(token, productId, 2);
    }

    // TEST 3 : Annulation de transaction

    @Test
    void shouldRollbackStockWhenSaleFails() throws Exception {

        String token = register();

        String productId = createProduct(token, 10);

        // Paiement insuffisant : la vente doit être refusée.

        postJson(
                "/api/sales",
                token,
                saleBody(productId, 7, 0)
        )
                .andExpect(status().isBadRequest());

        // Le stock initial doit être conservé.

        assertStock(token, productId, 10);

        // Aucun mouvement de vente ne doit être enregistré.

        assertMovementCount(token, productId, 1);

        mockMvc.perform(
                get("/api/sales")
                        .header("Authorization", "Bearer " + token)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // TEST 4 : Deux ventes simultanées

    @Test
    void shouldPreventConcurrentOverselling() throws Exception {

        String token = register();

        String productId = createProduct(token, 10);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            Callable<Integer> saleTask = () -> {

                ready.countDown();

                if (!start.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Délai de démarrage dépassé"
                    );
                }

                return postJson(
                        "/api/sales",
                        token,
                        saleBody(productId, 7, 700)
                )
                        .andReturn()
                        .getResponse()
                        .getStatus();
            };

            Future<Integer> firstSale =
                    executor.submit(saleTask);

            Future<Integer> secondSale =
                    executor.submit(saleTask);

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            int firstStatus =
                    firstSale.get(30, TimeUnit.SECONDS);

            int secondStatus =
                    secondSale.get(30, TimeUnit.SECONDS);

            List<Integer> statuses =
                    List.of(firstStatus, secondStatus)
                            .stream()
                            .sorted()
                            .toList();

            assertEquals(List.of(200, 400), statuses);

            assertStock(token, productId, 3);

            assertMovementCount(token, productId, 2);

            mockMvc.perform(
                    get("/api/sales")
                            .header(
                                    "Authorization",
                                    "Bearer " + token
                            )
            )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(1));

        } finally {

            start.countDown();
            executor.shutdownNow();
        }
    }

    // MÉTHODES UTILITAIRES

    private String register() throws Exception {

        String uniqueId = UUID.randomUUID().toString();

        String body = objectMapper.writeValueAsString(
                Map.of(
                        "firstName", "Test",
                        "lastName", "Owner",
                        "email", uniqueId + "@example.com",
                        "password", "Test@12345",
                        "businessName", "Entreprise-" + uniqueId
                )
        );

        String response = mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
        )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("accessToken")
                .asText();
    }

    private String createProduct(
            String token,
            int currentStock
    ) throws Exception {

        String response = postJson(
                "/api/products",
                token,
                Map.of(
                        "name", "Huile 1L",
                        "sku", UUID.randomUUID().toString(),
                        "sellingPrice", 100,
                        "purchasePrice", 70,
                        "currentStock", currentStock,
                        "minimumStock", 5
                )
        )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("id")
                .asText();
    }

    private ResultActions postJson(
            String path,
            String token,
            Object body
    ) throws Exception {

        return mockMvc.perform(
                post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
        );
    }

    private Map<String, Object> saleBody(
            String productId,
            int quantity,
            int paidAmount
    ) {

        return Map.of(
                "paymentMethod", "CASH",
                "paidAmount", paidAmount,
                "items", List.of(
                        Map.of(
                                "productId", productId,
                                "quantity", quantity
                        )
                )
        );
    }

    private void assertStock(
            String token,
            String productId,
            int expectedStock
    ) throws Exception {

        mockMvc.perform(
                get("/api/products/" + productId)
                        .header("Authorization", "Bearer " + token)
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.currentStock")
                                .value(expectedStock)
                );
    }

    private void assertMovementCount(
            String token,
            String productId,
            int expectedCount
    ) throws Exception {

        mockMvc.perform(
                get("/api/stock/movements")
                        .param("productId", productId)
                        .header("Authorization", "Bearer " + token)
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.data.totalElements")
                                .value(expectedCount)
                );
    }
}