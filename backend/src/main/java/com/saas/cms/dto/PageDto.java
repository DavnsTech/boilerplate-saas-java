package com.saas.cms.dto;

import com.saas.cms.entity.Page;
import java.time.LocalDateTime;
import java.util.Map;

public record PageDto(
    Long id,
    String title,
    String slug,
    String content,
    String metaTitle,
    String metaDescription,
    Boolean isPublished,
    LocalDateTime publishedAt,
    Long authorId,
    Page.PageType type,
    Map<String, String> titleI18n,
    Map<String, String> contentI18n
) {}

