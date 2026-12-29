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

import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.super-admin.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
class PaymentIntegrationTest {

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
    void shouldPayCustomerDebt() throws Exception {

        String token = register();
        String customerId = createCustomer(token, 500);

        mockMvc.perform(
                post("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody(200)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.debtBefore").value(500))
                .andExpect(jsonPath("$.data.debtAfter").value(300));

        assertCustomerDebt(token, 300);

        mockMvc.perform(
                get("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].amount")
                        .value(200));
    }

    @Test
    void shouldPaySupplierDebt() throws Exception {

        String token = register();
        String supplierId = createSupplier(token, 1000);

        mockMvc.perform(
                post("/api/payments/suppliers/" + supplierId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody(1000)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.debtBefore").value(1000))
                .andExpect(jsonPath("$.data.debtAfter").value(0));

        mockMvc.perform(
                get("/api/Suppliers")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalDebt").value(0));

        mockMvc.perform(
                get("/api/payments/suppliers/" + supplierId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void shouldRejectExcessivePayment() throws Exception {

        String token = register();
        String customerId = createCustomer(token, 500);

        mockMvc.perform(
                post("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody(600)))
                .andExpect(status().isBadRequest());

        assertCustomerDebt(token, 500);

        mockMvc.perform(
                get("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    void shouldPreventDuplicatePayment() throws Exception {

        String token = register();
        String customerId = createCustomer(token, 500);

        String body = paymentBody(200);

        String firstResponse = mockMvc.perform(
                post("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String secondResponse = mockMvc.perform(
                post("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String firstId = objectMapper.readTree(firstResponse)
                .path("data").path("id").asText();

        String secondId = objectMapper.readTree(secondResponse)
                .path("data").path("id").asText();

        assertFalse(firstId.isBlank());
        assertEquals(firstId, secondId);

        assertCustomerDebt(token, 300);

        mockMvc.perform(
                get("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void shouldIsolatePaymentsBetweenTenants() throws Exception {

        String tokenA = register();
        String tokenB = register();

        String customerId = createCustomer(tokenA, 500);
        String supplierId = createSupplier(tokenA, 1000);

        mockMvc.perform(
                post("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody(100)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(
                get("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isBadRequest());

        mockMvc.perform(
                post("/api/payments/suppliers/" + supplierId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentBody(100)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(
                get("/api/payments/suppliers/" + supplierId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isBadRequest());

        assertCustomerDebt(tokenA, 500);

        mockMvc.perform(
                get("/api/Suppliers")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalDebt").value(1000));
    }

    @Test
    void shouldIncreaseDebtAfterCreditSaleAndPurchase()
            throws Exception {

        String token = register();

        String customerId = createCustomer(token, 100);
        String supplierId = createSupplier(token, 50);
        String productId = createProduct(token);

        String saleBody = objectMapper.writeValueAsString(
                Map.of(
                        "customerId", customerId,
                        "paymentMethod", "CREDIT",
                        "paidAmount", 40,
                        "items", List.of(Map.of(
                                "productId", productId,
                                "quantity", 1
                        ))
                )
        );

        mockMvc.perform(
                post("/api/sales")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(saleBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalAmount").value(100))
                .andExpect(jsonPath("$.data.changeAmount").value(0));

        // Dette initiale : 100 DH
        // Nouvelle dette : 100 - 40 = 60 DH
        assertCustomerDebt(token, 160);

        String purchaseBody = objectMapper.writeValueAsString(
                Map.of(
                        "supplierId", supplierId,
                        "paidAmount", 40,
                        "referenceNumber", "ACH-" + UUID.randomUUID(),
                        "items", List.of(Map.of(
                                "productId", productId,
                                "quantity", 2,
                                "unitPrice", 70
                        ))
                )
        );

        mockMvc.perform(
                post("/api/purchases")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(purchaseBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalAmount").value(140))
                .andExpect(jsonPath("$.data.remainingDebt").value(100));

        mockMvc.perform(
                get("/api/Suppliers")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalDebt").value(150));

        mockMvc.perform(
                get("/api/products/" + productId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currentStock").value(21));
    }

    @Test
    void shouldPreventConcurrentOverpayment() throws Exception {

        String token = register();
        String customerId = createCustomer(token, 100);

        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            Callable<Integer> task = () -> {

                start.await();

                return mockMvc.perform(
                        post("/api/payments/customers/" + customerId)
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(paymentBody(70)))
                        .andReturn()
                        .getResponse()
                        .getStatus();
            };

            Future<Integer> first = executor.submit(task);
            Future<Integer> second = executor.submit(task);

            start.countDown();

            int status1 = first.get(30, TimeUnit.SECONDS);
            int status2 = second.get(30, TimeUnit.SECONDS);

            assertTrue(
                    (status1 == 200 && status2 == 400)
                    || (status1 == 400 && status2 == 200)
            );
        }

        assertCustomerDebt(token, 30);

        mockMvc.perform(
                get("/api/payments/customers/" + customerId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    // ===============================
    // Méthodes utilitaires
    // ===============================

    private String register() throws Exception {

        String body = objectMapper.writeValueAsString(
                Map.of(
                        "firstName", "Test",
                        "lastName", "Owner",
                        "email", UUID.randomUUID() + "@example.com",
                        "password", "Test@12345",
                        "businessName", "Entreprise-" + UUID.randomUUID()
                )
        );

        String response = mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data").path("accessToken").asText();
    }

    private String createCustomer(String token, int debt)
            throws Exception {

        return createResource(
                token,
                "/api/customers",
                Map.of(
                        "fullName", "Client Test",
                        "initialDebt", debt
                )
        );
    }

    private String createSupplier(String token, int debt)
            throws Exception {

        return createResource(
                token,
                "/api/Suppliers",
                Map.of(
                        "companyName", "Fournisseur Test",
                        "initialDebt", debt
                )
        );
    }

    private String createProduct(String token)
            throws Exception {

        return createResource(
                token,
                "/api/products",
                Map.of(
                        "name", "Huile 1L",
                        "sku", UUID.randomUUID().toString(),
                        "sellingPrice", 100,
                        "purchasePrice", 70,
                        "currentStock", 20,
                        "minimumStock", 5
                )
        );
    }

    private String createResource(
            String token,
            String endpoint,
            Map<String, Object> body
    ) throws Exception {

        String response = mockMvc.perform(
                post(endpoint)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data").path("id").asText();
    }

    private String paymentBody(int amount) throws Exception {

        return objectMapper.writeValueAsString(
                Map.of(
                        "requestId", UUID.randomUUID().toString(),
                        "amount", amount,
                        "paymentMethod", "CASH"
                )
        );
    }

    private void assertCustomerDebt(String token, int debt)
            throws Exception {

        mockMvc.perform(
                get("/api/customers")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].totalDebt").value(debt));
    }
}