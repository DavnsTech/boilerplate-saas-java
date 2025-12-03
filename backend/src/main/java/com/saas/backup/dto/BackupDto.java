package com.saas.backup.dto;

import java.time.LocalDateTime;

public record BackupDto(
    Long id,
    Long tenantId,
    String filename,
    Long fileSize,
    String type,
    String status,
    String description,
    Integer versionNumber,
    LocalDateTime createdAt,
    LocalDateTime completedAt
) {}

