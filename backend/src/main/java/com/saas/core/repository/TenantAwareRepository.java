package com.saas.core.repository;

import com.saas.core.entity.TenantAwareEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface TenantAwareRepository<T extends TenantAwareEntity, ID> extends JpaRepository<T, ID> {

    List<T> findByTenantId(Long tenantId);

    Optional<T> findByIdAndTenantId(ID id, Long tenantId);

    List<T> findByTenantIdAndDeletedAtIsNull(Long tenantId);

    void deleteByIdAndTenantId(ID id, Long tenantId);

    boolean existsByIdAndTenantId(ID id, Long tenantId);
}

