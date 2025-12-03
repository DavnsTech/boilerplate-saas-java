package com.saas.logging.dto;

import java.util.Map;

public record LogStats(
    long total,
    Map<String, Long> byLevel
) {}

