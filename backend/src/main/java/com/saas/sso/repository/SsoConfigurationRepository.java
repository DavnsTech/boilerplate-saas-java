package com.saas.sso.repository;

import com.saas.sso.entity.SsoConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SsoConfigurationRepository extends JpaRepository<SsoConfiguration, Long> {

    List<SsoConfiguration> findByTenantIdAndIsEnabled(Long tenantId, Boolean isEnabled);

    Optional<SsoConfiguration> findByTenantIdAndProvider(Long tenantId, SsoConfiguration.SsoProvider provider);

    List<SsoConfiguration> findByTenantId(Long tenantId);
}

