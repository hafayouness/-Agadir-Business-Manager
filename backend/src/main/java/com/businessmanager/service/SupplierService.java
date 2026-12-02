package com.businessmanager.service;

import com.businessmanager.dto.supplier.SupplierDto;
import com.businessmanager.dto.supplier.SupplierRequest;
import java.util.List;
import java.util.UUID;

public interface SupplierService {
    List<SupplierDto> getAll();
    SupplierDto create(SupplierRequest request);
    SupplierDto update(UUID id, SupplierRequest request);
    void delete(UUID id);
}