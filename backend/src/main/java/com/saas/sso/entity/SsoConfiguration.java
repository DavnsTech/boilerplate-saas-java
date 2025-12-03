package com.saas.sso.entity;

import com.saas.core.entity.TenantAwareEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "sso_configurations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenant_id", "provider"})
})
public class SsoConfiguration extends TenantAwareEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SsoProvider provider;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @Column(name = "client_secret_encrypted", columnDefinition = "TEXT", nullable = false)
    private String clientSecretEncrypted;

    @Column(name = "authorization_uri")
    private String authorizationUri;

    @Column(name = "token_uri")
    private String tokenUri;

    @Column(name = "user_info_uri")
    private String userInfoUri;

    @Column(name = "jwk_set_uri")
    private String jwkSetUri;

    private String scopes;

    @Column(name = "is_enabled")
    private Boolean isEnabled = false;

    public enum SsoProvider {
        GOOGLE, MICROSOFT, OKTA, AUTH0, CUSTOM_OIDC
    }

    public SsoProvider getProvider() { return provider; }
    public void setProvider(SsoProvider provider) { this.provider = provider; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientSecretEncrypted() { return clientSecretEncrypted; }
    public void setClientSecretEncrypted(String clientSecretEncrypted) { this.clientSecretEncrypted = clientSecretEncrypted; }

    public String getAuthorizationUri() { return authorizationUri; }
    public void setAuthorizationUri(String authorizationUri) { this.authorizationUri = authorizationUri; }

    public String getTokenUri() { return tokenUri; }
    public void setTokenUri(String tokenUri) { this.tokenUri = tokenUri; }

    public String getUserInfoUri() { return userInfoUri; }
    public void setUserInfoUri(String userInfoUri) { this.userInfoUri = userInfoUri; }

    public String getJwkSetUri() { return jwkSetUri; }
    public void setJwkSetUri(String jwkSetUri) { this.jwkSetUri = jwkSetUri; }

    public String getScopes() { return scopes; }
    public void setScopes(String scopes) { this.scopes = scopes; }

    public Boolean getIsEnabled() { return isEnabled; }
    public void setIsEnabled(Boolean isEnabled) { this.isEnabled = isEnabled; }
}

