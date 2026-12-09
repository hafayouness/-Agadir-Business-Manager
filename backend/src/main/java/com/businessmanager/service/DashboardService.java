package com.businessmanager.service;

import com.businessmanager.dto.dashboard.ChartDataDto;
import com.businessmanager.dto.dashboard.DashboardStatsDto;
import java.util.List;

public interface DashboardService {
    DashboardStatsDto getStats();
    List<ChartDataDto> getSalesChart();
}