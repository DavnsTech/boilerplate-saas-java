package com.saas.admin.repository;

import com.saas.admin.entity.Translation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TranslationRepository extends JpaRepository<Translation, Long> {

    List<Translation> findByLocale(String locale);

    List<Translation> findByLocaleAndTenantIdIsNull(String locale);

    List<Translation> findByLocaleAndTenantId(String locale, Long tenantId);

    List<Translation> findByLocaleAndNamespace(String locale, String namespace);

    Optional<Translation> findByLocaleAndKeyAndTenantIdIsNull(String locale, String key);

    Optional<Translation> findByLocaleAndKeyAndTenantId(String locale, String key, Long tenantId);

    @Query("SELECT DISTINCT t.locale FROM Translation t")
    List<String> findAllLocales();

    @Query("SELECT DISTINCT t.namespace FROM Translation t WHERE t.namespace IS NOT NULL")
    List<String> findAllNamespaces();
}

