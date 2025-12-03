package com.saas.admin.dto;

import java.util.Map;

public record ThemeDto(
    Long id,
    String code,
    String name,
    Boolean isDefault,
    Map<String, String> colors,
    Map<String, String> fonts,
    Map<String, String> variables
) {}

