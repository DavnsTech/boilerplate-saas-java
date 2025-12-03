package com.saas.metrics.dto;

public record TenantGrowthPoint(
    String date,
    long count
) {}

