package com.saas.module.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "modules")
public class Module extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "requires_plan")
    private String requiresPlan;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    private String icon;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    
    public boolean isEnabled() { return enabled != null && enabled; }

    public String getRequiresPlan() { return requiresPlan; }
    public void setRequiresPlan(String requiresPlan) { this.requiresPlan = requiresPlan; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}

