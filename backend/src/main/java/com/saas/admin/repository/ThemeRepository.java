package com.saas.admin.repository;

import com.saas.admin.entity.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ThemeRepository extends JpaRepository<Theme, Long> {

    Optional<Theme> findByCode(String code);

    Optional<Theme> findByIsDefaultTrue();

    boolean existsByCode(String code);
}

