package com.transport.co2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transport.co2.dto.ChartResponse;
import com.transport.co2.dto.DashboardFilterRequest;
import com.transport.co2.dto.DashboardKpiResponse;
import com.transport.co2.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/kpis")
    public DashboardKpiResponse getKpis(@ModelAttribute DashboardFilterRequest filter) {
        return dashboardService.getKpis(filter);
    }

    @GetMapping("/charts/emissions-by-circuit")
    public ChartResponse getEmissionsByCircuit(
            @ModelAttribute DashboardFilterRequest filter,
            @RequestParam(defaultValue = "5") int limit) {
        return dashboardService.getEmissionsByCircuit(filter, limit);
    }

    @GetMapping("/charts/emissions-by-agency")
    public ChartResponse getEmissionsByAgency(@ModelAttribute DashboardFilterRequest filter) {
        return dashboardService.getEmissionsByAgency(filter);
    }

    @GetMapping("/charts/emissions-by-shift")
    public ChartResponse getEmissionsByShift(@ModelAttribute DashboardFilterRequest filter) {
        return dashboardService.getEmissionsByShift(filter);
    }

    @GetMapping("/charts/monthly-evolution")
    public ChartResponse getMonthlyEvolution(@ModelAttribute DashboardFilterRequest filter) {
        return dashboardService.getMonthlyEvolution(filter);
    }
}
