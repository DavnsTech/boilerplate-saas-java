package com.saas.metrics.controller;

import com.saas.metrics.dto.*;
import com.saas.metrics.service.MetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/metrics")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STAFF_GLOBAL')")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardMetrics> getDashboardMetrics() {
        return ResponseEntity.ok(metricsService.getDashboardMetrics());
    }

    @GetMapping("/revenue")
    public ResponseEntity<List<RevenueDataPoint>> getRevenue(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(metricsService.getRevenueOverTime(days));
    }

    @GetMapping("/tenants/growth")
    public ResponseEntity<List<TenantGrowthPoint>> getTenantGrowth(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(metricsService.getTenantGrowth(days));
    }

    @GetMapping("/plans/distribution")
    public ResponseEntity<PlanDistribution> getPlanDistribution() {
        return ResponseEntity.ok(metricsService.getPlanDistribution());
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<TenantMetrics> getTenantMetrics(@PathVariable Long tenantId) {
        return ResponseEntity.ok(metricsService.getTenantMetrics(tenantId));
    }
}

