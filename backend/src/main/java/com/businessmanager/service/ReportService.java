package com.businessmanager.service;

import com.businessmanager.dto.report.StockValueDto;
import com.businessmanager.dto.report.TopProductDto;

import java.util.List;

public interface ReportService {
    List<TopProductDto> getTopProducts();
    StockValueDto getStockValue();
}