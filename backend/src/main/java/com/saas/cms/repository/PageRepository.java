package com.saas.cms.repository;

import com.saas.cms.entity.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PageRepository extends JpaRepository<Page, Long> {

    List<Page> findByTenantIdAndIsPublishedOrderByCreatedAtDesc(Long tenantId, Boolean isPublished);

    List<Page> findByTenantIdAndTypeAndIsPublished(Long tenantId, Page.PageType type, Boolean isPublished);

    Optional<Page> findByTenantIdAndSlug(Long tenantId, String slug);

    Optional<Page> findByTenantIdAndSlugAndIsPublished(Long tenantId, String slug, Boolean isPublished);

    boolean existsByTenantIdAndSlug(Long tenantId, String slug);
}

