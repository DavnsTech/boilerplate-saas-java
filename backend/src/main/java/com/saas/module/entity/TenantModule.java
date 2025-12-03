package com.saas.module.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "tenant_modules", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenant_id", "module_id"})
})
public class TenantModule extends BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false)
    private Boolean enabled = true;

    @ElementCollection
    @CollectionTable(name = "tenant_module_settings", joinColumns = @JoinColumn(name = "tenant_module_id"))
    @MapKeyColumn(name = "setting_key")
    @Column(name = "setting_value")
    private Map<String, String> settings = new HashMap<>();

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public Map<String, String> getSettings() { return settings; }
    public void setSettings(Map<String, String> settings) { this.settings = settings; }
}

