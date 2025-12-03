package com.saas.logging.dto;

import com.saas.logging.entity.ApplicationLog;
import java.time.LocalDateTime;

public record LogFilter(
    ApplicationLog.LogLevel level,
    String search,
    String loggerName,
    Long tenantId,
    LocalDateTime since
) {}

