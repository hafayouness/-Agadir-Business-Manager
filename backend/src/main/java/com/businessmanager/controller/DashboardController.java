package com.businessmanager.controller;

import com.businessmanager.dto.dashboard.ChartDataDto;
import com.businessmanager.dto.dashboard.DashboardStatsDto;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<DashboardStatsDto> getStats() {
        return ApiResponse.ok(dashboardService.getStats());
    }

    @GetMapping("/chart")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<List<ChartDataDto>> getChart() {
        return ApiResponse.ok(dashboardService.getSalesChart());
    }
}