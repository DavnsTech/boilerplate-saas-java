package com.saas.metrics.dto;

import java.math.BigDecimal;

public record RevenueDataPoint(
    String date,
    BigDecimal amount
) {}

