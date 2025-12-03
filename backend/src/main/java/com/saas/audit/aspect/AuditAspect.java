package com.saas.audit.aspect;

import com.saas.audit.annotation.Audited;
import com.saas.audit.service.AuditService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @AfterReturning(pointcut = "@annotation(audited)", returning = "result")
    public void auditMethod(JoinPoint joinPoint, Audited audited, Object result) {
        String action = audited.action();
        String entityType = audited.entityType().isEmpty() ? null : audited.entityType();

        Long entityId = extractEntityId(result);

        auditService.log(action, entityType, entityId);
    }

    private Long extractEntityId(Object result) {
        if (result == null) return null;

        try {
            var method = result.getClass().getMethod("getId");
            Object id = method.invoke(result);
            if (id instanceof Long) return (Long) id;
            if (id instanceof Number) return ((Number) id).longValue();
        } catch (Exception ignored) {}

        return null;
    }
}

