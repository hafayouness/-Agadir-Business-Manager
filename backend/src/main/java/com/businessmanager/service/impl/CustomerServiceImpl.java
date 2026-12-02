package com.businessmanager.service.impl;

import com.businessmanager.dto.customer.CustomerDto;
import com.businessmanager.dto.customer.CustomerRequest;
import com.businessmanager.entity.Customer;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CustomerRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public List<CustomerDto> getAll() {
        UUID tenantId = TenantContext.requireTenantId();
        return customerRepository.findByTenantIdOrderByFullNameAsc(tenantId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CustomerDto create(CustomerRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant tenant = new Tenant(); tenant.setId(tenantId);

        Customer customer = new Customer();
        customer.setTenant(tenant);
        customer.setFullName(request.fullName());
        customer.setPhone(request.phone());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setTotalDebt(request.initialDebt() != null ? request.initialDebt() : BigDecimal.ZERO);

        customerRepository.save(customer);
        return mapToDto(customer);
    }

    @Override
    @Transactional
    public CustomerDto update(UUID id, CustomerRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Customer customer = customerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new BusinessException("Client introuvable"));

        customer.setFullName(request.fullName());
        customer.setPhone(request.phone());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        if (request.initialDebt() != null) customer.setTotalDebt(request.initialDebt());

        customerRepository.save(customer);
        return mapToDto(customer);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        Customer customer = customerRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new BusinessException("Client introuvable"));
        customerRepository.delete(customer);
    }

    private CustomerDto mapToDto(Customer c) {
        return new CustomerDto(c.getId(), c.getFullName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getTotalDebt());
    }
}