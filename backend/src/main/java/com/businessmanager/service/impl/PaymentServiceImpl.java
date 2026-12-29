package com.businessmanager.service.impl;

import com.businessmanager.dto.payment.*;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.*;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.PaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;

    private final CustomerPaymentRepository customerPaymentRepository;
    private final SupplierPaymentRepository supplierPaymentRepository;

    // ==========================================
    // REMBOURSEMENT CLIENT
    // ==========================================

    @Override
    @Transactional
    public PaymentDto payCustomerDebt(
            UUID customerId,
            PaymentRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        PaymentRequest payment = validateRequest(request);

        Customer customer = customerRepository
                .findByIdAndTenantIdForUpdate(customerId, tenantId)
                .orElseThrow(() ->
                        new BusinessException("Client introuvable"));

        // Vérifier si ce paiement existe déjà.

        var existing = customerPaymentRepository
                .findByTenantIdAndRequestId(
                        tenantId, payment.requestId()
                );

        if (existing.isPresent()) {
            return verifyExistingPayment(
                    mapToDto(existing.get()),
                    customerId,
                    payment
            );
        }

        BigDecimal debtBefore = validateDebt(
                customer.getTotalDebt()
        );

        if (payment.amount().compareTo(debtBefore) > 0) {
            throw new BusinessException(
                    "Le montant dépasse la dette du client"
            );
        }

        BigDecimal debtAfter = debtBefore.subtract(
                payment.amount()
        );

        customer.setTotalDebt(debtAfter);

        CustomerPayment customerPayment =
                CustomerPayment.builder()
                        .customer(customer)
                        .requestId(payment.requestId())
                        .amount(payment.amount())
                        .debtBefore(debtBefore)
                        .debtAfter(debtAfter)
                        .paymentMethod(payment.paymentMethod())
                        .reference(payment.reference())
                        .note(payment.note())
                        .build();

        customerPayment.setTenant(customer.getTenant());

        try {

            return mapToDto(
                    customerPaymentRepository.saveAndFlush(
                            customerPayment
                    )
            );

        } catch (DataIntegrityViolationException e) {

            throw new BusinessException(
                    "Règlement invalide ou identifiant déjà utilisé"
            );
        }
    }

    // ==========================================
    // RÈGLEMENT FOURNISSEUR
    // ==========================================

    @Override
    @Transactional
    public PaymentDto paySupplierDebt(
            UUID supplierId,
            PaymentRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        PaymentRequest payment = validateRequest(request);

        Supplier supplier = supplierRepository
                .findByIdAndTenantIdForUpdate(supplierId, tenantId)
                .orElseThrow(() ->
                        new BusinessException("Fournisseur introuvable"));

        var existing = supplierPaymentRepository
                .findByTenantIdAndRequestId(
                        tenantId, payment.requestId()
                );

        if (existing.isPresent()) {
            return verifyExistingPayment(
                    mapToDto(existing.get()),
                    supplierId,
                    payment
            );
        }

        BigDecimal debtBefore = validateDebt(
                supplier.getTotalDebt()
        );

        if (payment.amount().compareTo(debtBefore) > 0) {

            throw new BusinessException(
                    "Le montant dépasse la dette fournisseur"
            );
        }

        BigDecimal debtAfter = debtBefore.subtract(
                payment.amount()
        );

        supplier.setTotalDebt(debtAfter);

        SupplierPayment supplierPayment =
                SupplierPayment.builder()
                        .supplier(supplier)
                        .requestId(payment.requestId())
                        .amount(payment.amount())
                        .debtBefore(debtBefore)
                        .debtAfter(debtAfter)
                        .paymentMethod(payment.paymentMethod())
                        .reference(payment.reference())
                        .note(payment.note())
                        .build();

        supplierPayment.setTenant(supplier.getTenant());

        try {

            return mapToDto(
                    supplierPaymentRepository.saveAndFlush(
                            supplierPayment
                    )
            );

        } catch (DataIntegrityViolationException e) {

            throw new BusinessException(
                    "Règlement invalide ou identifiant déjà utilisé"
            );
        }
    }

    // ==========================================
    // HISTORIQUE DES REMBOURSEMENTS CLIENTS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PaymentPageDto getCustomerPayments(
            UUID customerId,
            int page,
            int size) {

        UUID tenantId = TenantContext.requireTenantId();

        validatePagination(page, size);

        customerRepository
                .findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() ->
                        new BusinessException("Client introuvable"));

        Page<PaymentDto> payments =
                customerPaymentRepository
                        .findByTenantIdAndCustomerIdOrderByCreatedAtDescIdDesc(
                                tenantId,
                                customerId,
                                PageRequest.of(page, size)
                        )
                        .map(this::mapToDto);

        return toPageDto(payments);
    }

    // ==========================================
    // HISTORIQUE DES RÈGLEMENTS FOURNISSEURS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PaymentPageDto getSupplierPayments(
            UUID supplierId,
            int page,
            int size) {

        UUID tenantId = TenantContext.requireTenantId();

        validatePagination(page, size);

        supplierRepository
                .findByIdAndTenantId(supplierId, tenantId)
                .orElseThrow(() ->
                        new BusinessException("Fournisseur introuvable"));

        Page<PaymentDto> payments =
                supplierPaymentRepository
                        .findByTenantIdAndSupplierIdOrderByCreatedAtDescIdDesc(
                                tenantId,
                                supplierId,
                                PageRequest.of(page, size)
                        )
                        .map(this::mapToDto);

        return toPageDto(payments);
    }

    // ==========================================
    // VALIDATION DU PAIEMENT
    // ==========================================

    private PaymentRequest validateRequest(
            PaymentRequest request) {

        if (request == null
                || request.requestId() == null
                || request.amount() == null
                || request.paymentMethod() == null) {

            throw new BusinessException(
                    "Informations de paiement invalides"
            );
        }

        BigDecimal amount = normalizeMoney(request.amount());

        if (amount.signum() <= 0) {
            throw new BusinessException(
                    "Le montant doit être positif"
            );
        }

        String reference = normalizeText(
                request.reference(), 100
        );

        String note = normalizeText(
                request.note(), 255
        );

        return new PaymentRequest(
                request.requestId(),
                amount,
                request.paymentMethod(),
                reference,
                note
        );
    }

    private BigDecimal validateDebt(BigDecimal debt) {

        BigDecimal normalized = normalizeMoney(debt);

        if (normalized.signum() < 0) {
            throw new BusinessException("Dette invalide");
        }

        return normalized;
    }

    private BigDecimal normalizeMoney(BigDecimal value) {

        if (value == null) {
            throw new BusinessException("Montant invalide");
        }

        try {

            BigDecimal normalized = value.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );

            if (normalized.precision() > 19) {

                throw new BusinessException(
                        "Montant trop élevé"
                );
            }

            return normalized;

        } catch (ArithmeticException e) {

            throw new BusinessException(
                    "Le montant doit avoir au maximum deux décimales"
            );
        }
    }

    private String normalizeText(String value, int maxLength) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {
            throw new BusinessException("Texte trop long");
        }

        return normalized;
    }

    // ==========================================
    // PROTECTION CONTRE LES DOUBLONS
    // ==========================================

    private PaymentDto verifyExistingPayment(
            PaymentDto existing,
            UUID partyId,
            PaymentRequest request) {

        boolean samePayment =
                existing.partyId().equals(partyId)
                && existing.amount().compareTo(request.amount()) == 0
                && existing.paymentMethod() == request.paymentMethod()
                && Objects.equals(
                        existing.reference(), request.reference()
                )
                && Objects.equals(
                        existing.note(), request.note()
                );

        if (!samePayment) {

            throw new BusinessException(
                    "Cet identifiant est déjà utilisé pour un autre règlement"
            );
        }

        return existing;
    }

    // ==========================================
    // PAGINATION
    // ==========================================

    private void validatePagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("Pagination invalide");
        }
    }

    private PaymentPageDto toPageDto(Page<PaymentDto> page) {

        return new PaymentPageDto(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    // ==========================================
    // MAPPING DTO
    // ==========================================

    private PaymentDto mapToDto(CustomerPayment payment) {

        return new PaymentDto(
                payment.getId(),
                payment.getRequestId(),
                payment.getCustomer().getId(),
                payment.getCustomer().getFullName(),
                payment.getAmount(),
                payment.getDebtBefore(),
                payment.getDebtAfter(),
                payment.getPaymentMethod(),
                payment.getReference(),
                payment.getNote(),
                payment.getCreatedAt()
        );
    }

    private PaymentDto mapToDto(SupplierPayment payment) {

        return new PaymentDto(
                payment.getId(),
                payment.getRequestId(),
                payment.getSupplier().getId(),
                payment.getSupplier().getCompanyName(),
                payment.getAmount(),
                payment.getDebtBefore(),
                payment.getDebtAfter(),
                payment.getPaymentMethod(),
                payment.getReference(),
                payment.getNote(),
                payment.getCreatedAt()
        );
    }
}