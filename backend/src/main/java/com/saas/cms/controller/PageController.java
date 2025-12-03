package com.saas.cms.controller;

import com.saas.cms.dto.PageDto;
import com.saas.cms.entity.Page;
import com.saas.cms.service.PageService;
import com.saas.core.exception.ApiException;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pages")
public class PageController {

    private final PageService pageService;

    public PageController(PageService pageService) {
        this.pageService = pageService;
    }

    @GetMapping
    public ResponseEntity<List<PageDto>> getPages(
            @RequestParam(required = false) Page.PageType type) {
        Long tenantId = TenantContext.get();

        List<Page> pages = type != null
                ? pageService.getPagesByType(tenantId, type)
                : pageService.getPublishedPages(tenantId);

        return ResponseEntity.ok(pages.stream().map(this::toDto).toList());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<PageDto> getPage(@PathVariable String slug) {
        Long tenantId = TenantContext.get();
        Page page = pageService.getPublishedPage(tenantId, slug);
        return ResponseEntity.ok(toDto(page));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF', 'STAFF_GLOBAL')")
    public ResponseEntity<PageDto> createPage(@RequestBody PageDto dto) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) throw ApiException.badRequest("Tenant context required");

        Page page = pageService.createPage(tenantId, dto);
        return ResponseEntity.ok(toDto(page));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF', 'STAFF_GLOBAL')")
    public ResponseEntity<PageDto> updatePage(@PathVariable Long id, @RequestBody PageDto dto) {
        Page page = pageService.updatePage(id, dto);
        return ResponseEntity.ok(toDto(page));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF', 'STAFF_GLOBAL')")
    public ResponseEntity<Void> publishPage(@PathVariable Long id) {
        pageService.publishPage(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF', 'STAFF_GLOBAL')")
    public ResponseEntity<Void> unpublishPage(@PathVariable Long id) {
        pageService.unpublishPage(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'STAFF_GLOBAL')")
    public ResponseEntity<Void> deletePage(@PathVariable Long id) {
        pageService.deletePage(id);
        return ResponseEntity.noContent().build();
    }

    private PageDto toDto(Page p) {
        return new PageDto(p.getId(), p.getTitle(), p.getSlug(), p.getContent(),
                p.getMetaTitle(), p.getMetaDescription(), p.getIsPublished(),
                p.getPublishedAt(), p.getAuthorId(), p.getType(),
                p.getTitleI18n(), p.getContentI18n());
    }
}

