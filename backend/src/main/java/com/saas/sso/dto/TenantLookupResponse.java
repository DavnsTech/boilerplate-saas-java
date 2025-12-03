package com.saas.sso.dto;

import java.util.List;

public record TenantLookupResponse(
    List<TenantInfo> tenants
) {
    public record TenantInfo(Long id, String name, String slug) {}
}

