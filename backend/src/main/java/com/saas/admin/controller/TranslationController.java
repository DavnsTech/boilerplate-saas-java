package com.saas.admin.controller;

import com.saas.admin.dto.TranslationDto;
import com.saas.admin.service.TranslationService;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/translations")
public class TranslationController {

    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @GetMapping("/{locale}")
    public ResponseEntity<Map<String, String>> getTranslations(@PathVariable String locale) {
        return ResponseEntity.ok(translationService.getTranslationsForCurrentContext(locale));
    }

    @GetMapping("/locales")
    public ResponseEntity<List<String>> getAvailableLocales() {
        return ResponseEntity.ok(translationService.getAvailableLocales());
    }

    @GetMapping("/namespaces")
    public ResponseEntity<List<String>> getNamespaces() {
        return ResponseEntity.ok(translationService.getNamespaces());
    }

    @PostMapping("/{locale}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STAFF_GLOBAL')")
    public ResponseEntity<Void> setGlobalTranslation(@PathVariable String locale,
                                                      @RequestBody TranslationDto dto) {
        translationService.setTranslation(locale, dto.key(), dto.value(), dto.namespace(), null);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{locale}/tenant")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<Void> setTenantTranslation(@PathVariable String locale,
                                                      @RequestBody TranslationDto dto) {
        Long tenantId = TenantContext.get();
        translationService.setTranslation(locale, dto.key(), dto.value(), dto.namespace(), tenantId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{locale}/bulk")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STAFF_GLOBAL')")
    public ResponseEntity<Void> bulkSetGlobalTranslations(@PathVariable String locale,
                                                           @RequestParam(required = false) String namespace,
                                                           @RequestBody Map<String, String> translations) {
        translationService.bulkSetTranslations(locale, translations, namespace, null);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteTranslation(@PathVariable Long id) {
        translationService.deleteTranslation(id);
        return ResponseEntity.noContent().build();
    }
}

