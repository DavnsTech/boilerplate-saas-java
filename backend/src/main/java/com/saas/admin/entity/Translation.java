package com.saas.admin.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "translations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"locale", "translation_key", "tenant_id"})
})
public class Translation extends BaseEntity {

    @Column(nullable = false, length = 10)
    private String locale;

    @Column(name = "translation_key", nullable = false, length = 255)
    private String key;

    @Column(name = "translation_value", columnDefinition = "TEXT")
    private String value;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "namespace", length = 100)
    private String namespace;

    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }
}

