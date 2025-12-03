package com.saas.wiki.repository;

import com.saas.wiki.entity.WikiPage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WikiPageRepository extends JpaRepository<WikiPage, Long> {

    List<WikiPage> findByTenantIdAndIsPublishedOrderBySortOrder(Long tenantId, Boolean isPublished);

    List<WikiPage> findByTenantIdAndParentIdIsNullOrderBySortOrder(Long tenantId);

    List<WikiPage> findByParentIdOrderBySortOrder(Long parentId);

    Optional<WikiPage> findByTenantIdAndSlug(Long tenantId, String slug);
}

