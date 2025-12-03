package com.saas.admin.service;

import com.saas.admin.dto.ThemeDto;
import com.saas.admin.entity.Theme;
import com.saas.admin.repository.ThemeRepository;
import com.saas.core.exception.ApiException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ThemeService {

    private final ThemeRepository themeRepository;

    public ThemeService(ThemeRepository themeRepository) {
        this.themeRepository = themeRepository;
    }

    public List<Theme> getAllThemes() {
        return themeRepository.findAll();
    }

    @Cacheable(value = "themes", key = "'default'")
    public Theme getDefaultTheme() {
        return themeRepository.findByIsDefaultTrue()
                .orElseGet(() -> themeRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> ApiException.notFound("No themes configured")));
    }

    @Cacheable(value = "themes", key = "#code")
    public Theme getTheme(String code) {
        return themeRepository.findByCode(code)
                .orElseThrow(() -> ApiException.notFound("Theme not found"));
    }

    @Transactional
    @CacheEvict(value = "themes", allEntries = true)
    public Theme createTheme(ThemeDto dto) {
        if (themeRepository.existsByCode(dto.code())) {
            throw ApiException.badRequest("Theme code already exists");
        }

        Theme theme = new Theme();
        theme.setCode(dto.code());
        theme.setName(dto.name());
        theme.setColors(dto.colors());
        theme.setFonts(dto.fonts());
        theme.setVariables(dto.variables());
        theme.setIsDefault(false);

        return themeRepository.save(theme);
    }

    @Transactional
    @CacheEvict(value = "themes", allEntries = true)
    public Theme updateTheme(String code, ThemeDto dto) {
        Theme theme = getTheme(code);

        theme.setName(dto.name());
        if (dto.colors() != null) theme.setColors(dto.colors());
        if (dto.fonts() != null) theme.setFonts(dto.fonts());
        if (dto.variables() != null) theme.setVariables(dto.variables());

        return themeRepository.save(theme);
    }

    @Transactional
    @CacheEvict(value = "themes", allEntries = true)
    public void setDefaultTheme(String code) {
        Theme newDefault = getTheme(code);

        themeRepository.findByIsDefaultTrue().ifPresent(current -> {
            current.setIsDefault(false);
            themeRepository.save(current);
        });

        newDefault.setIsDefault(true);
        themeRepository.save(newDefault);
    }

    @Transactional
    @CacheEvict(value = "themes", allEntries = true)
    public void deleteTheme(String code) {
        Theme theme = getTheme(code);
        if (theme.getIsDefault()) {
            throw ApiException.badRequest("Cannot delete default theme");
        }
        themeRepository.delete(theme);
    }
}

