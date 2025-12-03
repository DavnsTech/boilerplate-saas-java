package com.saas.cms.entity;

import com.saas.core.entity.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "cms_pages", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenant_id", "slug"})
})
public class Page extends TenantAwareEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "meta_title")
    private String metaTitle;

    @Column(name = "meta_description", length = 500)
    private String metaDescription;

    @Column(name = "is_published")
    private Boolean isPublished = false;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "author_id")
    private Long authorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PageType type = PageType.CONTENT;

    @ElementCollection
    @CollectionTable(name = "cms_page_i18n", joinColumns = @JoinColumn(name = "page_id"))
    @MapKeyColumn(name = "locale")
    @Column(name = "title_i18n")
    private Map<String, String> titleI18n = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "cms_page_content_i18n", joinColumns = @JoinColumn(name = "page_id"))
    @MapKeyColumn(name = "locale")
    @Column(name = "content_i18n", columnDefinition = "TEXT")
    private Map<String, String> contentI18n = new HashMap<>();

    public enum PageType {
        CONTENT, LANDING, LEGAL, CUSTOM
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getMetaTitle() { return metaTitle; }
    public void setMetaTitle(String metaTitle) { this.metaTitle = metaTitle; }

    public String getMetaDescription() { return metaDescription; }
    public void setMetaDescription(String metaDescription) { this.metaDescription = metaDescription; }

    public Boolean getIsPublished() { return isPublished; }
    public void setIsPublished(Boolean isPublished) { this.isPublished = isPublished; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public PageType getType() { return type; }
    public void setType(PageType type) { this.type = type; }

    public Map<String, String> getTitleI18n() { return titleI18n; }
    public void setTitleI18n(Map<String, String> titleI18n) { this.titleI18n = titleI18n; }

    public Map<String, String> getContentI18n() { return contentI18n; }
    public void setContentI18n(Map<String, String> contentI18n) { this.contentI18n = contentI18n; }
}

