package com.businessmanager.service;

import com.businessmanager.dto.purchase.CreatePurchaseRequest;
import com.businessmanager.dto.purchase.PurchaseDto;
import java.util.List;
import java.util.UUID;

public interface PurchaseService {
    List<PurchaseDto> getAll();
    PurchaseDto create(CreatePurchaseRequest request);
    PurchaseDto getById(UUID id);
}