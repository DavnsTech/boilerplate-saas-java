package com.saas.chat.dto;

import java.time.LocalDateTime;

public record ChatMessageDto(
    Long id,
    Long roomId,
    Long senderId,
    String senderName,
    String content,
    String type,
    LocalDateTime createdAt
) {}

