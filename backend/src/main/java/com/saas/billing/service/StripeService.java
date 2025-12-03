package com.saas.billing.service;

import com.saas.billing.entity.Plan;
import com.saas.billing.entity.Subscription;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.core.exception.ApiException;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StripeService {

    private static final Logger log = LoggerFactory.getLogger(StripeService.class);

    @Value("${app.stripe.api-key:}")
    private String stripeApiKey;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private final TenantRepository tenantRepository;
    private final SubscriptionRepository subscriptionRepository;

    public StripeService(TenantRepository tenantRepository, SubscriptionRepository subscriptionRepository) {
        this.tenantRepository = tenantRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @PostConstruct
    public void init() {
        if (stripeApiKey != null && !stripeApiKey.isBlank()) {
            Stripe.apiKey = stripeApiKey;
            log.info("Stripe API initialized");
        } else {
            log.warn("Stripe API key not configured");
        }
    }

    @Transactional
    public String createCheckoutSession(Long tenantId, Plan plan, Subscription.BillingInterval interval) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));

        try {
            String customerId = getOrCreateCustomer(tenant);

            String priceId = interval == Subscription.BillingInterval.YEARLY
                    ? plan.getStripePriceIdYearly()
                    : plan.getStripePriceIdMonthly();

            if (priceId == null || priceId.isBlank()) {
                throw ApiException.badRequest("Plan price not configured in Stripe");
            }

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                    .setCustomer(customerId)
                    .setSuccessUrl(baseUrl + "/billing/success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(baseUrl + "/billing/cancel")
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPrice(priceId)
                            .setQuantity(1L)
                            .build())
                    .putMetadata("tenant_id", tenantId.toString())
                    .putMetadata("plan_id", plan.getId().toString())
                    .build();

            Session session = Session.create(params);
            return session.getUrl();

        } catch (StripeException e) {
            log.error("Stripe checkout error: {}", e.getMessage());
            throw ApiException.serverError("Payment system error");
        }
    }

    public String createBillingPortalSession(Long tenantId) {
        Subscription subscription = subscriptionRepository.findByTenantId(tenantId)
                .orElseThrow(() -> ApiException.notFound("No subscription found"));

        try {
            com.stripe.param.billingportal.SessionCreateParams params =
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(subscription.getStripeCustomerId())
                            .setReturnUrl(baseUrl + "/billing")
                            .build();

            com.stripe.model.billingportal.Session session =
                    com.stripe.model.billingportal.Session.create(params);

            return session.getUrl();

        } catch (StripeException e) {
            log.error("Stripe portal error: {}", e.getMessage());
            throw ApiException.serverError("Payment system error");
        }
    }

    private String getOrCreateCustomer(Tenant tenant) throws StripeException {
        if (tenant.getStripeCustomerId() != null) {
            return tenant.getStripeCustomerId();
        }

        CustomerCreateParams params = CustomerCreateParams.builder()
                .setName(tenant.getName())
                .putMetadata("tenant_id", tenant.getId().toString())
                .build();

        Customer customer = Customer.create(params);

        tenant.setStripeCustomerId(customer.getId());
        tenantRepository.save(tenant);

        return customer.getId();
    }
}

