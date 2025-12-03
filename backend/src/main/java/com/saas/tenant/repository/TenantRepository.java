package com.saas.tenant.repository;

import com.saas.tenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findBySlug(String slug);

    Optional<Tenant> findBySlugAndActiveTrue(String slug);

    Optional<Tenant> findByDomain(String domain);

    List<Tenant> findByActiveTrue();

    boolean existsBySlug(String slug);

    boolean existsByDomain(String domain);
}

