package com.saas.sso.dto;

import com.saas.sso.entity.SsoConfiguration;

public record SsoConfigDto(
    Long id,
    SsoConfiguration.SsoProvider provider,
    String clientId,
    String clientSecret,
    String authorizationUri,
    String tokenUri,
    String userInfoUri,
    String jwkSetUri,
    String scopes,
    Boolean isEnabled
) {}

