package com.businessmanager.service;

import com.businessmanager.dto.customer.CustomerDto;
import com.businessmanager.dto.customer.CustomerRequest;
import java.util.List;
import java.util.UUID;

public interface CustomerService {
    List<CustomerDto> getAll();
    CustomerDto create(CustomerRequest request);
    CustomerDto update(UUID id, CustomerRequest request);
    void delete(UUID id);
}