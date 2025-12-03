package com.saas.legal.entity;

import com.saas.core.entity.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "legal_documents", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenant_id", "type"})
})
public class LegalDocument extends TenantAwareEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @ElementCollection
    @CollectionTable(name = "legal_document_i18n", joinColumns = @JoinColumn(name = "document_id"))
    @MapKeyColumn(name = "locale")
    @Column(name = "content_i18n", columnDefinition = "TEXT")
    private Map<String, String> contentI18n = new HashMap<>();

    public enum DocumentType {
        PRIVACY_POLICY, TERMS_OF_SERVICE, COOKIE_POLICY, GDPR_NOTICE, DATA_PROCESSING_AGREEMENT, ACCEPTABLE_USE
    }

    public DocumentType getType() { return type; }
    public void setType(DocumentType type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }

    public LocalDateTime getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDateTime effectiveDate) { this.effectiveDate = effectiveDate; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Map<String, String> getContentI18n() { return contentI18n; }
    public void setContentI18n(Map<String, String> contentI18n) { this.contentI18n = contentI18n; }
}

