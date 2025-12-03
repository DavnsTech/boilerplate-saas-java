package com.saas.admin.entity;

import com.saas.core.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "themes")
public class Theme extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "is_default")
    private Boolean isDefault = false;

    @ElementCollection
    @CollectionTable(name = "theme_colors", joinColumns = @JoinColumn(name = "theme_id"))
    @MapKeyColumn(name = "color_key")
    @Column(name = "color_value")
    private Map<String, String> colors = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "theme_fonts", joinColumns = @JoinColumn(name = "theme_id"))
    @MapKeyColumn(name = "font_key")
    @Column(name = "font_value")
    private Map<String, String> fonts = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "theme_variables", joinColumns = @JoinColumn(name = "theme_id"))
    @MapKeyColumn(name = "variable_key")
    @Column(name = "variable_value")
    private Map<String, String> variables = new HashMap<>();

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }

    public Map<String, String> getColors() { return colors; }
    public void setColors(Map<String, String> colors) { this.colors = colors; }

    public Map<String, String> getFonts() { return fonts; }
    public void setFonts(Map<String, String> fonts) { this.fonts = fonts; }

    public Map<String, String> getVariables() { return variables; }
    public void setVariables(Map<String, String> variables) { this.variables = variables; }
}

