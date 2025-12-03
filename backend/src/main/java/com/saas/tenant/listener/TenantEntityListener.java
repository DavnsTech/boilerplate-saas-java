package com.saas.tenant.listener;

import com.saas.core.entity.TenantAwareEntity;
import com.saas.tenant.context.TenantContext;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

public class TenantEntityListener {

    @PrePersist
    public void setTenantOnCreate(TenantAwareEntity entity) {
        if (entity.getTenantId() == null && TenantContext.isSet()) {
            entity.setTenantId(TenantContext.get());
        }
    }

    @PreUpdate
    public void validateTenantOnUpdate(TenantAwareEntity entity) {
        if (TenantContext.isSet() && entity.getTenantId() != null) {
            Long currentTenant = TenantContext.get();
            if (!currentTenant.equals(entity.getTenantId())) {
                throw new SecurityException("Cannot modify entity from different tenant");
            }
        }
    }
}

