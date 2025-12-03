package com.saas.core.service;

import com.saas.core.entity.TenantAwareEntity;
import com.saas.core.exception.ApiException;
import com.saas.tenant.context.TenantContext;

public abstract class TenantAwareService {

    protected Long getCurrentTenantId() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context not set");
        }
        return tenantId;
    }

    protected void setTenantId(TenantAwareEntity entity) {
        if (entity.getTenantId() == null) {
            entity.setTenantId(getCurrentTenantId());
        }
    }

    protected void validateTenantAccess(TenantAwareEntity entity) {
        Long currentTenantId = getCurrentTenantId();
        if (!currentTenantId.equals(entity.getTenantId())) {
            throw ApiException.forbidden("Access denied to this resource");
        }
    }
}

