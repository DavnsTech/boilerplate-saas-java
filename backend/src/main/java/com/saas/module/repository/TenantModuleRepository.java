package com.saas.module.repository;

import com.saas.module.entity.TenantModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TenantModuleRepository extends JpaRepository<TenantModule, Long> {

    List<TenantModule> findByTenantId(Long tenantId);

    List<TenantModule> findByTenantIdAndEnabled(Long tenantId, boolean enabled);

    @Query("SELECT tm FROM TenantModule tm WHERE tm.tenantId = :tenantId AND tm.module.code = :moduleCode")
    Optional<TenantModule> findByTenantIdAndModuleCode(Long tenantId, String moduleCode);
}

