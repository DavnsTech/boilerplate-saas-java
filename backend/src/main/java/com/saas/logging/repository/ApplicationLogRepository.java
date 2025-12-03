package com.saas.logging.repository;

import com.saas.logging.entity.ApplicationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface ApplicationLogRepository extends JpaRepository<ApplicationLog, Long> {

    Page<ApplicationLog> findByLevelOrderByLoggedAtDesc(ApplicationLog.LogLevel level, Pageable pageable);

    Page<ApplicationLog> findByLoggerNameContainingOrderByLoggedAtDesc(String loggerName, Pageable pageable);

    Page<ApplicationLog> findByMessageContainingOrderByLoggedAtDesc(String search, Pageable pageable);

    Page<ApplicationLog> findByTenantIdOrderByLoggedAtDesc(Long tenantId, Pageable pageable);

    @Query("SELECT l FROM ApplicationLog l WHERE l.loggedAt >= :since ORDER BY l.loggedAt DESC")
    Page<ApplicationLog> findRecent(LocalDateTime since, Pageable pageable);

    @Query("SELECT l.level, COUNT(l) FROM ApplicationLog l WHERE l.loggedAt >= :since GROUP BY l.level")
    List<Object[]> countByLevelSince(LocalDateTime since);

    @Query("SELECT l FROM ApplicationLog l WHERE l.level = 'ERROR' ORDER BY l.loggedAt DESC")
    Page<ApplicationLog> findErrors(Pageable pageable);

    void deleteByLoggedAtBefore(LocalDateTime before);
}

