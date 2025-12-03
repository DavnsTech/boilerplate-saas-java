package com.saas.jobs;

import com.saas.audit.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Component
public class CleanupJob {

    private static final Logger log = LoggerFactory.getLogger(CleanupJob.class);

    @Value("${app.jobs.audit-retention-days:90}")
    private int auditRetentionDays;

    private final AuditLogRepository auditLogRepository;

    public CleanupJob(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Scheduled(cron = "${app.jobs.cleanup-cron:0 0 3 * * ?}")
    @Transactional
    public void cleanupOldAuditLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(auditRetentionDays);
        log.info("Running audit log cleanup, removing entries before {}", cutoff);

        // In production, use batch delete for performance
        auditLogRepository.findAll().stream()
                .filter(audit -> audit.getCreatedAt().isBefore(cutoff))
                .forEach(auditLogRepository::delete);

        log.info("Audit log cleanup completed");
    }
}

