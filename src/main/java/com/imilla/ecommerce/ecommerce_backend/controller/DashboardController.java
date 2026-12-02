package com.imilla.ecommerce.ecommerce_backend.controller;

import com.imilla.ecommerce.ecommerce_backend.dto.MetricsResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.dto.SummaryResponseDTO;
import com.imilla.ecommerce.ecommerce_backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/admin/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponseDTO> getDates(){
        return ResponseEntity.ok(dashboardService.getSummaryDates());
    }

    @GetMapping("/metrics")
    public ResponseEntity<MetricsResponseDTO> getMetrics(){
        return ResponseEntity.ok(dashboardService.getMetrics());
    }
}
