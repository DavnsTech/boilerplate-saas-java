package com.saas.module.controller;

import com.saas.core.exception.ApiException;
import com.saas.module.dto.ModuleDto;
import com.saas.module.dto.TenantModuleDto;
import com.saas.module.entity.Module;
import com.saas.module.entity.TenantModule;
import com.saas.module.service.ModuleService;
import com.saas.tenant.context.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/modules")
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping
    public ResponseEntity<List<ModuleDto>> getAllModules() {
        List<ModuleDto> modules = moduleService.getAllModules()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/tenant")
    public ResponseEntity<List<TenantModuleDto>> getTenantModules() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        List<TenantModuleDto> modules = moduleService.getTenantModules(tenantId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(modules);
    }

    @PostMapping("/tenant/{moduleCode}/enable")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TenantModuleDto> enableModule(@PathVariable String moduleCode) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        TenantModule tm = moduleService.enableModule(tenantId, moduleCode);
        return ResponseEntity.ok(toDto(tm));
    }

    @PostMapping("/tenant/{moduleCode}/disable")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> disableModule(@PathVariable String moduleCode) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        moduleService.disableModule(tenantId, moduleCode);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/tenant/{moduleCode}/settings")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> updateSettings(@PathVariable String moduleCode,
                                                @RequestBody Map<String, String> settings) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            throw ApiException.badRequest("Tenant context required");
        }

        moduleService.updateModuleSettings(tenantId, moduleCode, settings);
        return ResponseEntity.noContent().build();
    }

    private ModuleDto toDto(Module m) {
        return new ModuleDto(m.getId(), m.getCode(), m.getName(), m.getDescription(),
                m.getEnabled(), m.getIcon(), m.getRequiresPlan());
    }

    private TenantModuleDto toDto(TenantModule tm) {
        return new TenantModuleDto(
                tm.getId(),
                tm.getModule().getCode(),
                tm.getModule().getName(),
                tm.getModule().getDescription(),
                tm.getEnabled(),
                tm.getModule().getIcon(),
                tm.getSettings()
        );
    }
}

