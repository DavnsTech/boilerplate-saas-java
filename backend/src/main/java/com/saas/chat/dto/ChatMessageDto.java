package com.saas.chat.dto;

import java.time.Instant;

public record ChatMessageDto(
    Long id,
    Long roomId,
    Long senderId,
    String senderName,
    String content,
    String type,
    Instant createdAt
) {}

