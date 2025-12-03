package com.saas.metrics.dto;

import java.math.BigDecimal;

public record DashboardMetrics(
    long totalTenants,
    long totalUsers,
    long activeSubscriptions,
    BigDecimal totalRevenue
) {}

