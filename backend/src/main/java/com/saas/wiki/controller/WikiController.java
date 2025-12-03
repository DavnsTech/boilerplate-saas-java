package com.saas.wiki.controller;

import com.saas.core.exception.ApiException;
import com.saas.tenant.context.TenantContext;
import com.saas.wiki.dto.WikiPageDto;
import com.saas.wiki.entity.WikiPage;
import com.saas.wiki.repository.WikiPageRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wiki")
public class WikiController {

    private final WikiPageRepository wikiPageRepository;

    public WikiController(WikiPageRepository wikiPageRepository) {
        this.wikiPageRepository = wikiPageRepository;
    }

    @GetMapping
    public ResponseEntity<List<WikiPageDto>> getPages() {
        Long tenantId = TenantContext.get();
        List<WikiPageDto> pages = wikiPageRepository.findByTenantIdAndIsPublishedOrderBySortOrder(tenantId, true)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(pages);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<WikiPageDto> getPage(@PathVariable String slug) {
        Long tenantId = TenantContext.get();
        WikiPage page = wikiPageRepository.findByTenantIdAndSlug(tenantId, slug)
                .orElseThrow(() -> ApiException.notFound("Page not found"));
        return ResponseEntity.ok(toDto(page));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF')")
    public ResponseEntity<WikiPageDto> createPage(@RequestBody WikiPageDto dto) {
        Long tenantId = TenantContext.get();

        WikiPage page = new WikiPage();
        page.setTenantId(tenantId);
        page.setTitle(dto.title());
        page.setSlug(dto.slug());
        page.setContent(dto.content());
        page.setParentId(dto.parentId());
        page.setAuthorId(dto.authorId());
        page.setIsPublished(dto.isPublished());

        page = wikiPageRepository.save(page);
        return ResponseEntity.ok(toDto(page));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF')")
    public ResponseEntity<WikiPageDto> updatePage(@PathVariable Long id, @RequestBody WikiPageDto dto) {
        WikiPage page = wikiPageRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Page not found"));

        page.setTitle(dto.title());
        page.setSlug(dto.slug());
        page.setContent(dto.content());
        page.setParentId(dto.parentId());
        page.setIsPublished(dto.isPublished());

        page = wikiPageRepository.save(page);
        return ResponseEntity.ok(toDto(page));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_STAFF')")
    public ResponseEntity<Void> deletePage(@PathVariable Long id) {
        wikiPageRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private WikiPageDto toDto(WikiPage p) {
        return new WikiPageDto(p.getId(), p.getTitle(), p.getSlug(), p.getContent(),
                p.getParentId(), p.getAuthorId(), p.getIsPublished(), p.getSortOrder());
    }
}

