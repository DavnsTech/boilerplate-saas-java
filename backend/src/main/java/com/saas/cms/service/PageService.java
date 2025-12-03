package com.saas.cms.service;

import com.saas.cms.dto.PageDto;
import com.saas.cms.entity.Page;
import com.saas.cms.repository.PageRepository;
import com.saas.core.exception.ApiException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PageService {

    private final PageRepository pageRepository;

    public PageService(PageRepository pageRepository) {
        this.pageRepository = pageRepository;
    }

    @Cacheable(value = "pages", key = "#tenantId + '-' + #slug")
    public Page getPublishedPage(Long tenantId, String slug) {
        return pageRepository.findByTenantIdAndSlugAndIsPublished(tenantId, slug, true)
                .orElseThrow(() -> ApiException.notFound("Page not found"));
    }

    public Page getPage(Long tenantId, String slug) {
        return pageRepository.findByTenantIdAndSlug(tenantId, slug)
                .orElseThrow(() -> ApiException.notFound("Page not found"));
    }

    public List<Page> getPublishedPages(Long tenantId) {
        return pageRepository.findByTenantIdAndIsPublishedOrderByCreatedAtDesc(tenantId, true);
    }

    public List<Page> getPagesByType(Long tenantId, Page.PageType type) {
        return pageRepository.findByTenantIdAndTypeAndIsPublished(tenantId, type, true);
    }

    @Transactional
    @CacheEvict(value = "pages", key = "#tenantId + '-' + #dto.slug()")
    public Page createPage(Long tenantId, PageDto dto) {
        if (pageRepository.existsByTenantIdAndSlug(tenantId, dto.slug())) {
            throw ApiException.badRequest("Page with this slug already exists");
        }

        Page page = new Page();
        page.setTenantId(tenantId);
        updatePageFromDto(page, dto);

        return pageRepository.save(page);
    }

    @Transactional
    @CacheEvict(value = "pages", allEntries = true)
    public Page updatePage(Long id, PageDto dto) {
        Page page = pageRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Page not found"));

        updatePageFromDto(page, dto);

        return pageRepository.save(page);
    }

    @Transactional
    @CacheEvict(value = "pages", allEntries = true)
    public void publishPage(Long id) {
        Page page = pageRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Page not found"));

        page.setIsPublished(true);
        page.setPublishedAt(LocalDateTime.now());
        pageRepository.save(page);
    }

    @Transactional
    @CacheEvict(value = "pages", allEntries = true)
    public void unpublishPage(Long id) {
        Page page = pageRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Page not found"));

        page.setIsPublished(false);
        pageRepository.save(page);
    }

    @Transactional
    @CacheEvict(value = "pages", allEntries = true)
    public void deletePage(Long id) {
        pageRepository.deleteById(id);
    }

    private void updatePageFromDto(Page page, PageDto dto) {
        page.setTitle(dto.title());
        page.setSlug(dto.slug());
        page.setContent(dto.content());
        page.setMetaTitle(dto.metaTitle());
        page.setMetaDescription(dto.metaDescription());
        page.setType(dto.type() != null ? dto.type() : Page.PageType.CONTENT);
        page.setAuthorId(dto.authorId());
        if (dto.titleI18n() != null) page.setTitleI18n(dto.titleI18n());
        if (dto.contentI18n() != null) page.setContentI18n(dto.contentI18n());
    }
}

