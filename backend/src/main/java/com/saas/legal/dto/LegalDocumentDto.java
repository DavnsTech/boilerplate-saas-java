package com.saas.legal.dto;

import com.saas.legal.entity.LegalDocument;
import java.time.LocalDateTime;
import java.util.Map;

public record LegalDocumentDto(
    Long id,
    LegalDocument.DocumentType type,
    String title,
    String content,
    Integer versionNumber,
    LocalDateTime effectiveDate,
    Boolean isActive,
    Map<String, String> contentI18n
) {}

