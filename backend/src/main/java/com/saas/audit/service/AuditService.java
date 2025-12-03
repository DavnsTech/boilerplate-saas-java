package com.saas.audit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.audit.entity.AuditLog;
import com.saas.audit.repository.AuditLogRepository;
import com.saas.tenant.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.util.Map;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @Async
    public void logAction(String action, String entityType, Long entityId, Map<String, Object> details) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setTenantId(TenantContext.get());
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);

            if (details != null) {
                auditLog.setDetails(objectMapper.writeValueAsString(details));
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                auditLog.setUserEmail(auth.getName());
            }

            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                auditLog.setIpAddress(getClientIp(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
            }

            auditLogRepository.save(auditLog);
            log.debug("Audit logged: {} on {} {}", action, entityType, entityId);

        } catch (Exception e) {
            log.error("Failed to log audit: {}", e.getMessage());
        }
    }

    public void log(String action, String entityType, Long entityId) {
        logAction(action, entityType, entityId, null);
    }

    public void log(String action) {
        logAction(action, null, null, null);
    }

    public Page<AuditLog> getTenantAuditLogs(Long tenantId, Pageable pageable) {
        return auditLogRepository.findByTenantIdOrderByCreatedAtDesc(tenantId, pageable);
    }

    public Page<AuditLog> getGlobalAuditLogs(Pageable pageable) {
        return auditLogRepository.findByTenantIdIsNullOrderByCreatedAtDesc(pageable);
    }

    public Page<AuditLog> getUserAuditLogs(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

