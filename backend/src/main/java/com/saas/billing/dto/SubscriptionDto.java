package com.saas.billing.dto;

import java.time.LocalDateTime;

public record SubscriptionDto(
    Long id,
    String planName,
    String planDisplayName,
    String status,
    String billingInterval,
    LocalDateTime periodEnd
) {}

