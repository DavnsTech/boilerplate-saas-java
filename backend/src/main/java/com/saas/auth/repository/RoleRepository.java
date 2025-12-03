package com.saas.auth.repository;

import com.saas.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByCode(String code);

    List<Role> findBySystemTrue();

    List<Role> findByTenantId(Long tenantId);

    List<Role> findByTenantIdOrSystemTrue(Long tenantId);
}

