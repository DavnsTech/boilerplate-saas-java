package com.saas.billing.dto;

import java.math.BigDecimal;
import java.util.Map;

public record PlanDto(
    Long id,
    String name,
    String displayName,
    String description,
    BigDecimal monthlyPrice,
    BigDecimal yearlyPrice,
    Map<String, String> features
) {}

