package com.saas.billing.controller;

import com.saas.billing.dto.CheckoutRequest;
import com.saas.billing.dto.PlanDto;
import com.saas.billing.dto.SubscriptionDto;
import com.saas.billing.entity.Plan;
import com.saas.billing.entity.Subscription;
import com.saas.billing.repository.PlanRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.billing.service.StripeService;
import com.saas.core.exception.ApiException;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing")
public class BillingController {

    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final StripeService stripeService;

    public BillingController(PlanRepository planRepository,
                              SubscriptionRepository subscriptionRepository,
                              StripeService stripeService) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.stripeService = stripeService;
    }

    @GetMapping("/plans")
    public ResponseEntity<List<PlanDto>> getPlans() {
        List<PlanDto> plans = planRepository.findByActiveOrderBySortOrder(true)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/subscription")
    public ResponseEntity<SubscriptionDto> getCurrentSubscription() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        Subscription subscription = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> ApiException.notFound("No subscription found"));

        return ResponseEntity.ok(toDto(subscription));
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, String>> createCheckout(@RequestBody CheckoutRequest request) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> ApiException.notFound("Plan not found"));

        String checkoutUrl = stripeService.createCheckoutSession(tenantId, plan, request.billingInterval());

        return ResponseEntity.ok(Map.of("url", checkoutUrl));
    }

    @PostMapping("/portal")
    public ResponseEntity<Map<String, String>> createPortalSession() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        String portalUrl = stripeService.createBillingPortalSession(tenantId);

        return ResponseEntity.ok(Map.of("url", portalUrl));
    }

    private PlanDto toDto(Plan plan) {
        return new PlanDto(
                plan.getId(),
                plan.getName(),
                plan.getDisplayName(),
                plan.getDescription(),
                plan.getMonthlyPrice(),
                plan.getYearlyPrice(),
                plan.getFeatures()
        );
    }

    private SubscriptionDto toDto(Subscription sub) {
        return new SubscriptionDto(
                sub.getId(),
                sub.getPlan().getName(),
                sub.getPlan().getDisplayName(),
                sub.getStatus().name(),
                sub.getBillingInterval().name(),
                sub.getCurrentPeriodEnd()
        );
    }
}

