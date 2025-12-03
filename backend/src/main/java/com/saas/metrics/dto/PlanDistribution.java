package com.saas.metrics.dto;

import java.util.Map;

public record PlanDistribution(
    Map<String, Long> distribution
) {}

