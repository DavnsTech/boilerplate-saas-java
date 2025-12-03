package com.saas.backup.repository;

import com.saas.backup.entity.Backup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface BackupRepository extends JpaRepository<Backup, Long> {

    Page<Backup> findByTenantIdIsNullOrderByCreatedAtDesc(Pageable pageable);

    Page<Backup> findByTenantIdOrderByCreatedAtDesc(Long tenantId, Pageable pageable);

    List<Backup> findByTenantIdAndStatusOrderByVersionNumberDesc(Long tenantId, Backup.BackupStatus status);

    @Query("SELECT MAX(b.versionNumber) FROM Backup b WHERE b.tenantId = :tenantId")
    Optional<Integer> findMaxVersionByTenantId(Long tenantId);

    @Query("SELECT MAX(b.versionNumber) FROM Backup b WHERE b.tenantId IS NULL")
    Optional<Integer> findMaxVersionGlobal();

    List<Backup> findByStatus(Backup.BackupStatus status);
}

