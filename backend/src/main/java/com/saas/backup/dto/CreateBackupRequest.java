package com.saas.backup.dto;

import com.saas.backup.entity.Backup;

public record CreateBackupRequest(
    Long tenantId,
    Backup.BackupType type,
    String description
) {}

