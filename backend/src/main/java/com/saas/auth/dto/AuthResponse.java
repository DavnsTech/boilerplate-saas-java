package com.saas.auth.dto;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    UserDto user
) {
    public record UserDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        Long tenantId,
        String role
    ) {}
}

