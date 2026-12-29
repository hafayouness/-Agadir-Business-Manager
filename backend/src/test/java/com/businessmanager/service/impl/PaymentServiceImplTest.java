package com.businessmanager.service.impl;

import com.businessmanager.dto.payment.PaymentRequest;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.*;
import com.businessmanager.security.TenantContext;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private CustomerPaymentRepository customerPaymentRepository;

    @Mock
    private SupplierPaymentRepository supplierPaymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private UUID tenantId;
    private UUID customerId;
    private UUID supplierId;

    private Customer customer;
    private Supplier supplier;

    @BeforeEach
    void setUp() {

        tenantId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        supplierId = UUID.randomUUID();

        TenantContext.setTenantId(tenantId);

        Tenant tenant = new Tenant();
        tenant.setId(tenantId);

        customer = new Customer();
        customer.setId(customerId);
        customer.setTenant(tenant);
        customer.setFullName("Client Al Baraka");
        customer.setTotalDebt(new BigDecimal("500.00"));

        supplier = new Supplier();
        supplier.setId(supplierId);
        supplier.setTenant(tenant);
        supplier.setCompanyName("Fournisseur Agadir");
        supplier.setTotalDebt(new BigDecimal("1000.00"));
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    private PaymentRequest createRequest(String amount) {

        return new PaymentRequest(
                UUID.randomUUID(),
                new BigDecimal(amount),
                SettlementMethod.CASH,
                null,
                null
        );
    }

    @Test
    void shouldPayCustomerDebtPartially() {

        PaymentRequest request = createRequest("200.00");

        when(customerRepository.findByIdAndTenantIdForUpdate(
                customerId, tenantId
        )).thenReturn(Optional.of(customer));

        when(customerPaymentRepository.saveAndFlush(
                any(CustomerPayment.class)
        )).thenAnswer(invocation -> {
            CustomerPayment payment = invocation.getArgument(0);
            payment.setId(UUID.randomUUID());
            return payment;
        });

        var result = paymentService.payCustomerDebt(
                customerId, request
        );

        assertEquals(
                new BigDecimal("300.00"),
                customer.getTotalDebt()
        );

        assertEquals(
                new BigDecimal("500.00"),
                result.debtBefore()
        );

        assertEquals(
                new BigDecimal("300.00"),
                result.debtAfter()
        );

        ArgumentCaptor<CustomerPayment> captor =
                ArgumentCaptor.forClass(CustomerPayment.class);

        verify(customerPaymentRepository)
                .saveAndFlush(captor.capture());

        assertEquals(
                tenantId,
                captor.getValue().getTenant().getId()
        );

        assertEquals(
                request.requestId(),
                captor.getValue().getRequestId()
        );
    }

    @Test
    void shouldPaySupplierDebtCompletely() {

        PaymentRequest request = createRequest("1000.00");

        when(supplierRepository.findByIdAndTenantIdForUpdate(
                supplierId, tenantId
        )).thenReturn(Optional.of(supplier));

        when(supplierPaymentRepository.saveAndFlush(
                any(SupplierPayment.class)
        )).thenAnswer(invocation -> {
            SupplierPayment payment = invocation.getArgument(0);
            payment.setId(UUID.randomUUID());
            return payment;
        });

        var result = paymentService.paySupplierDebt(
                supplierId, request
        );

        assertEquals(
                new BigDecimal("0.00"),
                supplier.getTotalDebt()
        );

        assertEquals(
                new BigDecimal("0.00"),
                result.debtAfter()
        );

        verify(supplierPaymentRepository)
                .saveAndFlush(any(SupplierPayment.class));
    }

    @Test
    void shouldRejectPaymentGreaterThanCustomerDebt() {

        PaymentRequest request = createRequest("600.00");

        when(customerRepository.findByIdAndTenantIdForUpdate(
                customerId, tenantId
        )).thenReturn(Optional.of(customer));

        assertThrows(
                BusinessException.class,
                () -> paymentService.payCustomerDebt(
                        customerId, request
                )
        );

        assertEquals(
                new BigDecimal("500.00"),
                customer.getTotalDebt()
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }

    @Test
    void shouldRejectCustomerFromAnotherTenant() {

        PaymentRequest request = createRequest("100.00");

        when(customerRepository.findByIdAndTenantIdForUpdate(
                customerId, tenantId
        )).thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> paymentService.payCustomerDebt(
                        customerId, request
                )
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }

    @Test
    void shouldRejectNegativePayment() {

        PaymentRequest request = createRequest("-100.00");

        assertThrows(
                BusinessException.class,
                () -> paymentService.payCustomerDebt(
                        customerId, request
                )
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }

    @Test
    void shouldRejectZeroPayment() {

        PaymentRequest request = createRequest("0.00");

        assertThrows(
                BusinessException.class,
                () -> paymentService.payCustomerDebt(
                        customerId, request
                )
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }

    @Test
    void shouldPreventDuplicatePayment() {

        PaymentRequest request = createRequest("200.00");

        customer.setTotalDebt(new BigDecimal("300.00"));

        CustomerPayment existingPayment =
                new CustomerPayment();

        existingPayment.setId(UUID.randomUUID());
        existingPayment.setTenant(customer.getTenant());
        existingPayment.setCustomer(customer);
        existingPayment.setRequestId(request.requestId());
        existingPayment.setAmount(new BigDecimal("200.00"));
        existingPayment.setDebtBefore(new BigDecimal("500.00"));
        existingPayment.setDebtAfter(new BigDecimal("300.00"));
        existingPayment.setPaymentMethod(SettlementMethod.CASH);

        when(customerRepository.findByIdAndTenantIdForUpdate(
                customerId, tenantId
        )).thenReturn(Optional.of(customer));

        when(customerPaymentRepository.findByTenantIdAndRequestId(
                tenantId, request.requestId()
        )).thenReturn(Optional.of(existingPayment));

        var result = paymentService.payCustomerDebt(
                customerId, request
        );

        assertEquals(existingPayment.getId(), result.id());

        assertEquals(
                new BigDecimal("300.00"),
                customer.getTotalDebt()
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }

    @Test
    void shouldRejectConflictingPaymentRequest() {

        PaymentRequest request = createRequest("250.00");

        customer.setTotalDebt(new BigDecimal("300.00"));

        CustomerPayment existingPayment =
                new CustomerPayment();

        existingPayment.setId(UUID.randomUUID());
        existingPayment.setTenant(customer.getTenant());
        existingPayment.setCustomer(customer);
        existingPayment.setRequestId(request.requestId());
        existingPayment.setAmount(new BigDecimal("200.00"));
        existingPayment.setDebtBefore(new BigDecimal("500.00"));
        existingPayment.setDebtAfter(new BigDecimal("300.00"));
        existingPayment.setPaymentMethod(SettlementMethod.CASH);

        when(customerRepository.findByIdAndTenantIdForUpdate(
                customerId, tenantId
        )).thenReturn(Optional.of(customer));

        when(customerPaymentRepository.findByTenantIdAndRequestId(
                tenantId, request.requestId()
        )).thenReturn(Optional.of(existingPayment));

        assertThrows(
                BusinessException.class,
                () -> paymentService.payCustomerDebt(
                        customerId, request
                )
        );

        assertEquals(
                new BigDecimal("300.00"),
                customer.getTotalDebt()
        );

        verify(customerPaymentRepository, never())
                .saveAndFlush(any(CustomerPayment.class));
    }
}