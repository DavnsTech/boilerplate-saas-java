package com.saas.logging.controller;

import com.saas.logging.dto.LogFilter;
import com.saas.logging.dto.LogStats;
import com.saas.logging.entity.ApplicationLog;
import com.saas.logging.service.LogViewerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/logs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class LogViewerController {

    private final LogViewerService logViewerService;

    public LogViewerController(LogViewerService logViewerService) {
        this.logViewerService = logViewerService;
    }

    @GetMapping
    public ResponseEntity<Page<ApplicationLog>> getLogs(
            @RequestParam(required = false) ApplicationLog.LogLevel level,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String loggerName,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) LocalDateTime since,
            Pageable pageable) {

        LogFilter filter = new LogFilter(level, search, loggerName, tenantId, since);
        return ResponseEntity.ok(logViewerService.getLogs(filter, pageable));
    }

    @GetMapping("/errors")
    public ResponseEntity<Page<ApplicationLog>> getErrors(Pageable pageable) {
        return ResponseEntity.ok(logViewerService.getErrors(pageable));
    }

    @GetMapping("/stats")
    public ResponseEntity<LogStats> getStats(@RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(logViewerService.getStats(hours));
    }
}

