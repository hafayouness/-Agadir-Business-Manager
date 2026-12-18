package com.businessmanager.service;

import java.io.ByteArrayInputStream;
import java.util.UUID;

public interface ExcelExportService {
    ByteArrayInputStream exportProducts();
    ByteArrayInputStream exportSales();
    ByteArrayInputStream exportPurchases();
    ByteArrayInputStream exportCustomers();
}