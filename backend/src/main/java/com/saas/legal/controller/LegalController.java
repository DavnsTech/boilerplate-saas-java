package com.saas.legal.controller;

import com.saas.legal.dto.LegalDocumentDto;
import com.saas.legal.dto.LegalGeneratorRequest;
import com.saas.legal.entity.LegalDocument;
import com.saas.legal.service.LegalDocumentService;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/legal")
public class LegalController {

    private final LegalDocumentService documentService;

    public LegalController(LegalDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public ResponseEntity<List<LegalDocumentDto>> getDocuments() {
        Long tenantId = TenantContext.get();
        List<LegalDocumentDto> docs = documentService.getActiveDocuments(tenantId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(docs);
    }

    @GetMapping("/{type}")
    public ResponseEntity<LegalDocumentDto> getDocument(@PathVariable LegalDocument.DocumentType type,
                                                         @RequestParam(defaultValue = "en") String locale) {
        Long tenantId = TenantContext.get();
        LegalDocument doc = documentService.getDocument(tenantId, type);
        return ResponseEntity.ok(toLocalizedDto(doc, locale));
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<LegalDocumentDto> generateDocument(@RequestBody LegalGeneratorRequest request) {
        Long tenantId = TenantContext.get();
        LegalDocument doc = documentService.generateDocument(tenantId, request);
        return ResponseEntity.ok(toDto(doc));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<LegalDocumentDto> updateDocument(@PathVariable Long id,
                                                            @RequestBody LegalDocumentDto dto) {
        LegalDocument doc = documentService.updateDocument(id, dto);
        return ResponseEntity.ok(toDto(doc));
    }

    private LegalDocumentDto toDto(LegalDocument d) {
        return new LegalDocumentDto(d.getId(), d.getType(), d.getTitle(), d.getContent(),
                d.getVersionNumber(), d.getEffectiveDate(), d.getIsActive(), d.getContentI18n());
    }

    private LegalDocumentDto toLocalizedDto(LegalDocument d, String locale) {
        String content = d.getContentI18n().getOrDefault(locale, d.getContent());
        return new LegalDocumentDto(d.getId(), d.getType(), d.getTitle(), content,
                d.getVersionNumber(), d.getEffectiveDate(), d.getIsActive(), null);
    }
}

