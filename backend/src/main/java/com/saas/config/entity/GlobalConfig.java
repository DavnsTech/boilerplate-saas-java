package com.saas.config.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "global_config")
public class GlobalConfig extends BaseEntity {

    @Column(name = "config_key", nullable = false, unique = true)
    private String key;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String value;

    @Column(name = "value_type")
    private String valueType = "STRING";

    private String description;

    @Column(name = "is_secret")
    private boolean secret = false;

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getValueType() { return valueType; }
    public void setValueType(String valueType) { this.valueType = valueType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isSecret() { return secret; }
    public void setSecret(boolean secret) { this.secret = secret; }
}

