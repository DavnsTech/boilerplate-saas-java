package com.saas.legal.dto;

import com.saas.legal.entity.LegalDocument;

public record LegalGeneratorRequest(
    LegalDocument.DocumentType type,
    String companyName,
    String websiteUrl,
    String contactEmail,
    String jurisdiction
) {}

