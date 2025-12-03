package com.saas.sso.controller;

import com.saas.core.exception.ApiException;
import com.saas.sso.dto.SsoConfigDto;
import com.saas.sso.dto.TenantLookupResponse;
import com.saas.sso.entity.SsoConfiguration;
import com.saas.sso.service.SsoService;
import com.saas.tenant.context.TenantContext;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sso")
public class SsoController {

    private final SsoService ssoService;
    private final TenantRepository tenantRepository;

    public SsoController(SsoService ssoService, TenantRepository tenantRepository) {
        this.ssoService = ssoService;
        this.tenantRepository = tenantRepository;
    }

    @GetMapping("/lookup")
    public ResponseEntity<TenantLookupResponse> lookupTenantsByEmail(@RequestParam String email) {
        List<Long> tenantIds = ssoService.findTenantsByEmail(email);

        List<TenantLookupResponse.TenantInfo> tenants = tenantIds.stream()
                .map(id -> tenantRepository.findById(id).orElse(null))
                .filter(t -> t != null)
                .map(t -> new TenantLookupResponse.TenantInfo(t.getId(), t.getName(), t.getSlug()))
                .toList();

        return ResponseEntity.ok(new TenantLookupResponse(tenants));
    }

    @GetMapping("/providers")
    public ResponseEntity<List<SsoConfigDto>> getProviders() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) throw ApiException.badRequest("Tenant context required");

        List<SsoConfigDto> configs = ssoService.getEnabledConfigs(tenantId)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(configs);
    }

    @GetMapping("/configs")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<SsoConfigDto>> getAllConfigs() {
        Long tenantId = TenantContext.get();
        if (tenantId == null) throw ApiException.badRequest("Tenant context required");

        List<SsoConfigDto> configs = ssoService.getAllConfigs(tenantId)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(configs);
    }

    @PostMapping("/configs")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<SsoConfigDto> saveConfig(@RequestBody SsoConfigDto dto) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) throw ApiException.badRequest("Tenant context required");

        SsoConfiguration config = ssoService.createOrUpdateConfig(tenantId, dto);
        return ResponseEntity.ok(toDto(config));
    }

    @DeleteMapping("/configs/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> deleteConfig(@PathVariable Long id) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) throw ApiException.badRequest("Tenant context required");

        ssoService.deleteConfig(tenantId, id);
        return ResponseEntity.noContent().build();
    }

    private SsoConfigDto toDto(SsoConfiguration c) {
        return new SsoConfigDto(c.getId(), c.getProvider(), c.getClientId(), null,
                c.getAuthorizationUri(), c.getTokenUri(), c.getUserInfoUri(),
                c.getJwkSetUri(), c.getScopes(), c.getIsEnabled());
    }
}

