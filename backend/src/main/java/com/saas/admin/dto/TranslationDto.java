package com.saas.admin.dto;

public record TranslationDto(
    String key,
    String value,
    String namespace
) {}

