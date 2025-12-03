package com.saas.billing.repository;

import com.saas.billing.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByTenantId(Long tenantId);

    Optional<Subscription> findByStripeSubscriptionId(String stripeSubscriptionId);

    Optional<Subscription> findByStripeCustomerId(String stripeCustomerId);

    long countByStatus(Subscription.SubscriptionStatus status);

    long countByPlanIdAndStatus(Long planId, Subscription.SubscriptionStatus status);
}

