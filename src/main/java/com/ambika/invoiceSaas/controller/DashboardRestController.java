package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.DashboardResponse;
import com.ambika.invoiceSaas.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardRestController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardMetrics() {
        ApiResponse<DashboardResponse> response = dashboardService.getDashboardMetrics();
        return ResponseEntity.ok(response);
    }
}
