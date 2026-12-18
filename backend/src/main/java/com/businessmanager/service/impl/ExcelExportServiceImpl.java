package com.businessmanager.service.impl;

import com.businessmanager.entity.Product;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.ExcelExportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private final ProductRepository productRepository;

    @Override
    public ByteArrayInputStream exportProducts() {
        UUID tenantId = TenantContext.requireTenantId();
        List<Product> products = productRepository.findByTenantId(tenantId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Produits");

            
            Row header = sheet.createRow(0);
            String[] columns = {"Nom", "SKU", "Code-barres", "Prix Achat", "Prix Vente", "Stock", "Stock Min"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

     
            int rowIdx = 1;
            for (Product p : products) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.getName());
                row.createCell(1).setCellValue(p.getSku() != null ? p.getSku() : "");
                row.createCell(2).setCellValue(p.getBarcode() != null ? p.getBarcode() : "");
                row.createCell(3).setCellValue(p.getPurchasePrice().doubleValue());
                row.createCell(4).setCellValue(p.getSellingPrice().doubleValue());
                row.createCell(5).setCellValue(p.getCurrentStock());
                row.createCell(6).setCellValue(p.getMinimumStock());
            }

            for (int i = 0; i < columns.length; i++) sheet.autoSizeColumn(i);
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'export Excel", e);
        }
    }

    @Override
    public ByteArrayInputStream exportSales() {
        
        throw new UnsupportedOperationException("À venir");
    }

    @Override
    public ByteArrayInputStream exportPurchases() {
        throw new UnsupportedOperationException("À venir");
    }

    @Override
    public ByteArrayInputStream exportCustomers() {
        throw new UnsupportedOperationException("À venir");
    }
}