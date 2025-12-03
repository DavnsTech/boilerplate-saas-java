package com.saas.billing.dto;

import com.saas.billing.entity.Subscription.BillingInterval;

public record CheckoutRequest(
    Long planId,
    BillingInterval billingInterval
) {}

