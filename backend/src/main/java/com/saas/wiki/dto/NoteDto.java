package com.saas.wiki.dto;

public record NoteDto(
    Long id,
    String title,
    String content,
    Long ownerId,
    Boolean isPinned,
    String color
) {}

