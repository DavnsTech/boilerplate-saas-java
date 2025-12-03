package com.saas.wiki.entity;

import com.saas.core.entity.TenantAwareEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "notes")
public class Note extends TenantAwareEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "is_pinned")
    private Boolean isPinned = false;

    private String color;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public Boolean getIsPinned() { return isPinned; }
    public void setIsPinned(Boolean isPinned) { this.isPinned = isPinned; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}

