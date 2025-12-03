package com.saas.module.dto;

import java.util.Map;

public record TenantModuleDto(
    Long id,
    String code,
    String name,
    String description,
    Boolean enabled,
    String icon,
    Map<String, String> settings
) {}

