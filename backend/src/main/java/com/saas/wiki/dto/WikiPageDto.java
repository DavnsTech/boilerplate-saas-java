package com.saas.wiki.dto;

public record WikiPageDto(
    Long id,
    String title,
    String slug,
    String content,
    Long parentId,
    Long authorId,
    Boolean isPublished,
    Integer sortOrder
) {}

