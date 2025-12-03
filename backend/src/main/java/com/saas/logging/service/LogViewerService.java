package com.saas.logging.service;

import com.saas.logging.dto.LogFilter;
import com.saas.logging.dto.LogStats;
import com.saas.logging.entity.ApplicationLog;
import com.saas.logging.repository.ApplicationLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LogViewerService {

    private final ApplicationLogRepository logRepository;

    public LogViewerService(ApplicationLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public Page<ApplicationLog> getLogs(LogFilter filter, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "loggedAt")
        );

        if (filter.level() != null) {
            return logRepository.findByLevelOrderByLoggedAtDesc(filter.level(), sortedPageable);
        }
        if (filter.search() != null && !filter.search().isBlank()) {
            return logRepository.findByMessageContainingOrderByLoggedAtDesc(filter.search(), sortedPageable);
        }
        if (filter.loggerName() != null) {
            return logRepository.findByLoggerNameContainingOrderByLoggedAtDesc(filter.loggerName(), sortedPageable);
        }
        if (filter.tenantId() != null) {
            return logRepository.findByTenantIdOrderByLoggedAtDesc(filter.tenantId(), sortedPageable);
        }

        LocalDateTime since = filter.since() != null ? filter.since() : LocalDateTime.now().minusHours(24);
        return logRepository.findRecent(since, sortedPageable);
    }

    public Page<ApplicationLog> getErrors(Pageable pageable) {
        return logRepository.findErrors(pageable);
    }

    public LogStats getStats(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Object[]> counts = logRepository.countByLevelSince(since);

        Map<String, Long> levelCounts = new HashMap<>();
        long total = 0;

        for (Object[] row : counts) {
            ApplicationLog.LogLevel level = (ApplicationLog.LogLevel) row[0];
            Long count = (Long) row[1];
            levelCounts.put(level.name(), count);
            total += count;
        }

        return new LogStats(total, levelCounts);
    }

    @Transactional
    @Scheduled(cron = "0 0 4 * * ?")
    public void cleanupOldLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        logRepository.deleteByLoggedAtBefore(cutoff);
    }

    @Transactional
    public void log(ApplicationLog.LogLevel level, String loggerName, String message, String stackTrace, Long tenantId) {
        ApplicationLog log = new ApplicationLog();
        log.setLevel(level);
        log.setLoggerName(loggerName);
        log.setMessage(message);
        log.setStackTrace(stackTrace);
        log.setTenantId(tenantId);
        log.setThreadName(Thread.currentThread().getName());
        log.setLoggedAt(LocalDateTime.now());

        logRepository.save(log);
    }
}

