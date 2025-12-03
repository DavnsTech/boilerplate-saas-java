package com.saas.metrics.dto;

import java.math.BigDecimal;

public record TenantMetrics(
    long userCount,
    BigDecimal totalRevenue
) {}

