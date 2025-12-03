package com.saas.cms.controller;

import com.saas.cms.dto.PageDto;
import com.saas.cms.entity.Page;
import com.saas.cms.service.PageService;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/public/pages")
public class PublicPageController {

    private final PageService pageService;

    public PublicPageController(PageService pageService) {
        this.pageService = pageService;
    }

    @GetMapping
    public ResponseEntity<List<PageDto>> getPublicPages(
            @RequestHeader(value = "X-Tenant-ID", required = false) Long headerTenantId) {

        Long tenantId = headerTenantId != null ? headerTenantId : TenantContext.get();

        List<Page> pages = pageService.getPublishedPages(tenantId);
        return ResponseEntity.ok(pages.stream().map(this::toPublicDto).toList());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<PageDto> getPublicPage(
            @PathVariable String slug,
            @RequestHeader(value = "X-Tenant-ID", required = false) Long headerTenantId,
            @RequestParam(defaultValue = "en") String locale) {

        Long tenantId = headerTenantId != null ? headerTenantId : TenantContext.get();

        Page page = pageService.getPublishedPage(tenantId, slug);
        return ResponseEntity.ok(toLocalizedDto(page, locale));
    }

    private PageDto toPublicDto(Page p) {
        return new PageDto(p.getId(), p.getTitle(), p.getSlug(), p.getContent(),
                p.getMetaTitle(), p.getMetaDescription(), p.getIsPublished(),
                p.getPublishedAt(), null, p.getType(), null, null);
    }

    private PageDto toLocalizedDto(Page p, String locale) {
        String title = p.getTitleI18n().getOrDefault(locale, p.getTitle());
        String content = p.getContentI18n().getOrDefault(locale, p.getContent());

        return new PageDto(p.getId(), title, p.getSlug(), content,
                p.getMetaTitle(), p.getMetaDescription(), p.getIsPublished(),
                p.getPublishedAt(), null, p.getType(), null, null);
    }
}

