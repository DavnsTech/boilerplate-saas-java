package com.saas.tenant.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "tenants")
public class Tenant extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String domain;

    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;

    @Column(name = "plan_code")
    private String planCode;

    @Column(name = "default_locale")
    private String defaultLocale = "en";

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "sso_enabled")
    private boolean ssoEnabled = false;

    @Column(name = "sso_issuer")
    private String ssoIssuer;

    @Column(name = "sso_client_id")
    private String ssoClientId;

    @Column(name = "sso_client_secret_encrypted")
    private String ssoClientSecretEncrypted;

    @Column(columnDefinition = "TEXT")
    private String settings;

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getStripeCustomerId() { return stripeCustomerId; }
    public void setStripeCustomerId(String stripeCustomerId) { this.stripeCustomerId = stripeCustomerId; }
    public String getStripeSubscriptionId() { return stripeSubscriptionId; }
    public void setStripeSubscriptionId(String stripeSubscriptionId) { this.stripeSubscriptionId = stripeSubscriptionId; }
    public String getPlanCode() { return planCode; }
    public void setPlanCode(String planCode) { this.planCode = planCode; }
    public String getDefaultLocale() { return defaultLocale; }
    public void setDefaultLocale(String defaultLocale) { this.defaultLocale = defaultLocale; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isSsoEnabled() { return ssoEnabled; }
    public void setSsoEnabled(boolean ssoEnabled) { this.ssoEnabled = ssoEnabled; }
    public String getSsoIssuer() { return ssoIssuer; }
    public void setSsoIssuer(String ssoIssuer) { this.ssoIssuer = ssoIssuer; }
    public String getSsoClientId() { return ssoClientId; }
    public void setSsoClientId(String ssoClientId) { this.ssoClientId = ssoClientId; }
    public String getSsoClientSecretEncrypted() { return ssoClientSecretEncrypted; }
    public void setSsoClientSecretEncrypted(String ssoClientSecretEncrypted) { this.ssoClientSecretEncrypted = ssoClientSecretEncrypted; }
    public String getSettings() { return settings; }
    public void setSettings(String settings) { this.settings = settings; }
}

