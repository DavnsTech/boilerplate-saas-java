package com.saas.legal.repository;

import com.saas.legal.entity.LegalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LegalDocumentRepository extends JpaRepository<LegalDocument, Long> {

    List<LegalDocument> findByTenantIdAndIsActiveOrderByTypeAsc(Long tenantId, Boolean isActive);

    Optional<LegalDocument> findByTenantIdAndTypeAndIsActive(Long tenantId, LegalDocument.DocumentType type, Boolean isActive);

    Optional<LegalDocument> findByTenantIdAndType(Long tenantId, LegalDocument.DocumentType type);

    List<LegalDocument> findByTenantIdIsNullAndIsActive(Boolean isActive);
}

