package com.saas.admin.controller;

import com.saas.admin.dto.ThemeDto;
import com.saas.admin.entity.Theme;
import com.saas.admin.service.ThemeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/themes")
public class ThemeController {

    private final ThemeService themeService;

    public ThemeController(ThemeService themeService) {
        this.themeService = themeService;
    }

    @GetMapping
    public ResponseEntity<List<ThemeDto>> getAllThemes() {
        List<ThemeDto> themes = themeService.getAllThemes()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(themes);
    }

    @GetMapping("/default")
    public ResponseEntity<ThemeDto> getDefaultTheme() {
        return ResponseEntity.ok(toDto(themeService.getDefaultTheme()));
    }

    @GetMapping("/{code}")
    public ResponseEntity<ThemeDto> getTheme(@PathVariable String code) {
        return ResponseEntity.ok(toDto(themeService.getTheme(code)));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ThemeDto> createTheme(@RequestBody ThemeDto dto) {
        return ResponseEntity.ok(toDto(themeService.createTheme(dto)));
    }

    @PutMapping("/{code}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ThemeDto> updateTheme(@PathVariable String code, @RequestBody ThemeDto dto) {
        return ResponseEntity.ok(toDto(themeService.updateTheme(code, dto)));
    }

    @PostMapping("/{code}/set-default")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> setDefaultTheme(@PathVariable String code) {
        themeService.setDefaultTheme(code);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{code}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteTheme(@PathVariable String code) {
        themeService.deleteTheme(code);
        return ResponseEntity.noContent().build();
    }

    private ThemeDto toDto(Theme t) {
        return new ThemeDto(t.getId(), t.getCode(), t.getName(), t.getIsDefault(),
                t.getColors(), t.getFonts(), t.getVariables());
    }
}

