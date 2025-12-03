package com.saas.module.dto;

public record ModuleDto(
    Long id,
    String code,
    String name,
    String description,
    Boolean enabled,
    String icon,
    String requiresPlan
) {}

