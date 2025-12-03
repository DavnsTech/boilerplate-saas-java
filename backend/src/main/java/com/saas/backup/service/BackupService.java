package com.saas.backup.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.backup.entity.Backup;
import com.saas.backup.repository.BackupRepository;
import com.saas.core.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

@Service
public class BackupService {

    private static final Logger log = LoggerFactory.getLogger(BackupService.class);

    @Value("${app.backup.path:./backups}")
    private String backupPath;

    @Value("${app.backup.auto-enabled:false}")
    private boolean autoBackupEnabled;

    private final BackupRepository backupRepository;
    private final ObjectMapper objectMapper;

    public BackupService(BackupRepository backupRepository, ObjectMapper objectMapper) {
        this.backupRepository = backupRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Backup createBackup(Long tenantId, Backup.BackupType type, String description) {
        Integer nextVersion = getNextVersion(tenantId);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = String.format("backup_%s_%s_v%d.json.gz",
                tenantId != null ? "tenant_" + tenantId : "global",
                timestamp,
                nextVersion);

        Backup backup = new Backup();
        backup.setTenantId(tenantId);
        backup.setType(type);
        backup.setFilename(filename);
        backup.setFilePath(backupPath + "/" + filename);
        backup.setDescription(description);
        backup.setVersionNumber(nextVersion);
        backup.setStatus(Backup.BackupStatus.PENDING);

        backup = backupRepository.save(backup);

        executeBackupAsync(backup.getId());

        return backup;
    }

    @Async
    public void executeBackupAsync(Long backupId) {
        Backup backup = backupRepository.findById(backupId).orElse(null);
        if (backup == null) return;

        try {
            backup.setStatus(Backup.BackupStatus.IN_PROGRESS);
            backupRepository.save(backup);

            Path backupDir = Paths.get(backupPath);
            Files.createDirectories(backupDir);

            Map<String, Object> backupData = collectBackupData(backup.getTenantId(), backup.getType());

            Path filePath = Paths.get(backup.getFilePath());
            try (OutputStream fos = Files.newOutputStream(filePath);
                 GZIPOutputStream gzos = new GZIPOutputStream(fos)) {
                objectMapper.writeValue(gzos, backupData);
            }

            backup.setFileSize(Files.size(filePath));
            backup.setStatus(Backup.BackupStatus.COMPLETED);
            backup.setCompletedAt(LocalDateTime.now());

            log.info("Backup completed: {}", backup.getFilename());

        } catch (Exception e) {
            log.error("Backup failed: {}", e.getMessage());
            backup.setStatus(Backup.BackupStatus.FAILED);
            backup.setErrorMessage(e.getMessage());
        }

        backupRepository.save(backup);
    }

    public Page<Backup> getBackups(Long tenantId, Pageable pageable) {
        if (tenantId == null) {
            return backupRepository.findByTenantIdIsNullOrderByCreatedAtDesc(pageable);
        }
        return backupRepository.findByTenantIdOrderByCreatedAtDesc(tenantId, pageable);
    }

    public Backup getBackup(Long id) {
        return backupRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Backup not found"));
    }

    public byte[] downloadBackup(Long id) {
        Backup backup = getBackup(id);

        if (backup.getStatus() != Backup.BackupStatus.COMPLETED) {
            throw ApiException.badRequest("Backup not ready for download");
        }

        try {
            return Files.readAllBytes(Paths.get(backup.getFilePath()));
        } catch (IOException e) {
            throw ApiException.serverError("Failed to read backup file");
        }
    }

    @Transactional
    public void deleteBackup(Long id) {
        Backup backup = getBackup(id);

        try {
            Files.deleteIfExists(Paths.get(backup.getFilePath()));
        } catch (IOException e) {
            log.warn("Failed to delete backup file: {}", e.getMessage());
        }

        backupRepository.delete(backup);
    }

    @Scheduled(cron = "${app.backup.auto-cron:0 0 2 * * ?}")
    public void scheduledBackup() {
        if (!autoBackupEnabled) return;

        log.info("Running scheduled backup");
        createBackup(null, Backup.BackupType.FULL, "Scheduled automatic backup");
    }

    private Integer getNextVersion(Long tenantId) {
        Integer maxVersion = tenantId != null
                ? backupRepository.findMaxVersionByTenantId(tenantId).orElse(0)
                : backupRepository.findMaxVersionGlobal().orElse(0);
        return maxVersion + 1;
    }

    private Map<String, Object> collectBackupData(Long tenantId, Backup.BackupType type) {
        // Placeholder - actual implementation would export entity data
        return Map.of(
                "type", type.name(),
                "tenantId", tenantId != null ? tenantId : "global",
                "timestamp", LocalDateTime.now().toString(),
                "version", "1.0"
        );
    }
}

