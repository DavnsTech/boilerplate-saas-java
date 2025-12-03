package com.saas.backup.controller;

import com.saas.backup.dto.BackupDto;
import com.saas.backup.dto.CreateBackupRequest;
import com.saas.backup.entity.Backup;
import com.saas.backup.service.BackupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/backups")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class BackupController {

    private final BackupService backupService;

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @GetMapping
    public ResponseEntity<Page<BackupDto>> getBackups(
            @RequestParam(required = false) Long tenantId,
            Pageable pageable) {
        Page<BackupDto> backups = backupService.getBackups(tenantId, pageable)
                .map(this::toDto);
        return ResponseEntity.ok(backups);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BackupDto> getBackup(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(backupService.getBackup(id)));
    }

    @PostMapping
    public ResponseEntity<BackupDto> createBackup(@RequestBody CreateBackupRequest request) {
        Backup backup = backupService.createBackup(
                request.tenantId(),
                request.type(),
                request.description()
        );
        return ResponseEntity.ok(toDto(backup));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadBackup(@PathVariable Long id) {
        Backup backup = backupService.getBackup(id);
        byte[] data = backupService.downloadBackup(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + backup.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(data.length)
                .body(data);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBackup(@PathVariable Long id) {
        backupService.deleteBackup(id);
        return ResponseEntity.noContent().build();
    }

    private BackupDto toDto(Backup b) {
        return new BackupDto(
                b.getId(),
                b.getTenantId(),
                b.getFilename(),
                b.getFileSize(),
                b.getType().name(),
                b.getStatus().name(),
                b.getDescription(),
                b.getVersionNumber(),
                b.getCreatedAt(),
                b.getCompletedAt()
        );
    }
}

