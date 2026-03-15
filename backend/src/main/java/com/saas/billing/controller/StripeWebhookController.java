package com.saas.billing.controller;

import com.saas.billing.entity.Invoice;
import com.saas.billing.entity.Subscription;
import com.saas.billing.repository.InvoiceRepository;
import com.saas.billing.repository.PlanRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@RestController
@RequestMapping("/api/v1/webhooks")
public class StripeWebhookController {

    private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

    @Value("${app.stripe.webhook-secret:}")
    private String webhookSecret;

    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PlanRepository planRepository;

    public StripeWebhookController(SubscriptionRepository subscriptionRepository,
                                    InvoiceRepository invoiceRepository,
                                    PlanRepository planRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
        this.planRepository = planRepository;
    }

    @PostMapping("/stripe")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                                 @RequestHeader("Stripe-Signature") String sigHeader) {
        try {
            Event event;

            if (webhookSecret == null || webhookSecret.isBlank()) {
                log.error("Stripe webhook secret not configured, rejecting event");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Webhook secret not configured");
            }

            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

            log.info("Stripe webhook received: {}", event.getType());

            switch (event.getType()) {
                case "checkout.session.completed" -> handleCheckoutCompleted(event);
                case "customer.subscription.updated" -> handleSubscriptionUpdated(event);
                case "customer.subscription.deleted" -> handleSubscriptionDeleted(event);
                case "invoice.paid" -> handleInvoicePaid(event);
                case "invoice.payment_failed" -> handleInvoicePaymentFailed(event);
                default -> log.debug("Unhandled event type: {}", event.getType());
            }

            return ResponseEntity.ok("OK");

        } catch (Exception e) {
            log.error("Webhook error: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Webhook error");
        }
    }

    private void handleCheckoutCompleted(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (!(stripeObject instanceof com.stripe.model.checkout.Session session)) {
            log.warn("Could not deserialize checkout session from event: {}", event.getId());
            return;
        }

        String tenantIdStr = session.getMetadata().get("tenant_id");
        String planIdStr = session.getMetadata().get("plan_id");

        if (tenantIdStr == null || planIdStr == null) {
            log.warn("Missing metadata in checkout session: {}", session.getId());
            return;
        }

        Long tenantId = Long.parseLong(tenantIdStr);
        Long planId = Long.parseLong(planIdStr);

        planRepository.findById(planId).ifPresentOrElse(plan -> {
            Subscription subscription = subscriptionRepository.findByTenantId(tenantId)
                    .orElse(new Subscription());

            subscription.setTenantId(tenantId);
            subscription.setPlan(plan);
            subscription.setStripeSubscriptionId(session.getSubscription());
            subscription.setStripeCustomerId(session.getCustomer());
            subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);

            subscriptionRepository.save(subscription);
            log.info("Subscription created for tenant {}", tenantId);
        }, () -> log.warn("Plan not found: {}", planId));
    }

    private void handleSubscriptionUpdated(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (!(stripeObject instanceof com.stripe.model.Subscription stripeSub)) {
            log.warn("Could not deserialize subscription from event: {}", event.getId());
            return;
        }

        subscriptionRepository.findByStripeSubscriptionId(stripeSub.getId())
                .ifPresentOrElse(sub -> {
                    sub.setStatus(mapStatus(stripeSub.getStatus()));
                    sub.setCurrentPeriodStart(toLocalDateTime(stripeSub.getCurrentPeriodStart()));
                    sub.setCurrentPeriodEnd(toLocalDateTime(stripeSub.getCurrentPeriodEnd()));
                    subscriptionRepository.save(sub);
                    log.info("Subscription updated: {}", stripeSub.getId());
                }, () -> log.warn("Subscription not found for stripe ID: {}", stripeSub.getId()));
    }

    private void handleSubscriptionDeleted(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (!(stripeObject instanceof com.stripe.model.Subscription stripeSub)) {
            log.warn("Could not deserialize subscription from event: {}", event.getId());
            return;
        }

        subscriptionRepository.findByStripeSubscriptionId(stripeSub.getId())
                .ifPresentOrElse(sub -> {
                    sub.setStatus(Subscription.SubscriptionStatus.CANCELED);
                    sub.setCanceledAt(LocalDateTime.now());
                    subscriptionRepository.save(sub);
                    log.info("Subscription canceled: {}", stripeSub.getId());
                }, () -> log.warn("Subscription not found for stripe ID: {}", stripeSub.getId()));
    }

    private void handleInvoicePaid(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (stripeObject instanceof com.stripe.model.Invoice stripeInvoice) {
            subscriptionRepository.findByStripeCustomerId(stripeInvoice.getCustomer())
                    .ifPresent(sub -> {
                        Invoice invoice = invoiceRepository.findByStripeInvoiceId(stripeInvoice.getId())
                                .orElse(new Invoice());

                        invoice.setTenantId(sub.getTenantId());
                        invoice.setSubscription(sub);
                        invoice.setStripeInvoiceId(stripeInvoice.getId());
                        invoice.setAmount(BigDecimal.valueOf(stripeInvoice.getTotal() / 100.0));
                        invoice.setAmountPaid(BigDecimal.valueOf(stripeInvoice.getAmountPaid() / 100.0));
                        invoice.setStatus(Invoice.InvoiceStatus.PAID);
                        invoice.setInvoiceNumber(stripeInvoice.getNumber());
                        invoice.setInvoicePdfUrl(stripeInvoice.getInvoicePdf());
                        invoice.setHostedInvoiceUrl(stripeInvoice.getHostedInvoiceUrl());
                        invoice.setPaidAt(LocalDateTime.now());

                        invoiceRepository.save(invoice);
                        log.info("Invoice recorded: {}", stripeInvoice.getId());
                    });
        }
    }

    private void handleInvoicePaymentFailed(Event event) {
        StripeObject stripeObject = event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (stripeObject instanceof com.stripe.model.Invoice stripeInvoice) {
            log.warn("Invoice payment failed: {}", stripeInvoice.getId());
            // Could send notification email here
        }
    }

    private Subscription.SubscriptionStatus mapStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "active" -> Subscription.SubscriptionStatus.ACTIVE;
            case "past_due" -> Subscription.SubscriptionStatus.PAST_DUE;
            case "canceled" -> Subscription.SubscriptionStatus.CANCELED;
            case "incomplete" -> Subscription.SubscriptionStatus.INCOMPLETE;
            case "trialing" -> Subscription.SubscriptionStatus.TRIALING;
            default -> Subscription.SubscriptionStatus.ACTIVE;
        };
    }

    private LocalDateTime toLocalDateTime(Long timestamp) {
        return timestamp != null
                ? LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.systemDefault())
                : null;
    }
}

