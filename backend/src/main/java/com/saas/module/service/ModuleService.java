package com.saas.module.service;

import com.saas.core.exception.ApiException;
import com.saas.module.entity.Module;
import com.saas.module.entity.TenantModule;
import com.saas.module.repository.ModuleRepository;
import com.saas.module.repository.TenantModuleRepository;
import com.saas.tenant.context.TenantContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final TenantModuleRepository tenantModuleRepository;

    public ModuleService(ModuleRepository moduleRepository, TenantModuleRepository tenantModuleRepository) {
        this.moduleRepository = moduleRepository;
        this.tenantModuleRepository = tenantModuleRepository;
    }

    public List<Module> getAllModules() {
        return moduleRepository.findByEnabledOrderBySortOrder(true);
    }

    @Cacheable(value = "tenant-modules", key = "#tenantId")
    public List<TenantModule> getTenantModules(Long tenantId) {
        return tenantModuleRepository.findByTenantIdAndEnabled(tenantId, true);
    }

    public boolean isModuleEnabled(String moduleCode) {
        Long tenantId = TenantContext.get();
        if (tenantId == null) {
            return false;
        }
        return tenantModuleRepository.findByTenantIdAndModuleCode(tenantId, moduleCode)
                .map(TenantModule::getEnabled)
                .orElse(false);
    }

    @Transactional
    @CacheEvict(value = "tenant-modules", key = "#tenantId")
    public TenantModule enableModule(Long tenantId, String moduleCode) {
        Module module = moduleRepository.findByCode(moduleCode)
                .orElseThrow(() -> ApiException.notFound("Module not found"));

        if (!module.getEnabled()) {
            throw ApiException.badRequest("Module is disabled globally");
        }

        TenantModule tenantModule = tenantModuleRepository.findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseGet(() -> {
                    TenantModule tm = new TenantModule();
                    tm.setTenantId(tenantId);
                    tm.setModule(module);
                    return tm;
                });

        tenantModule.setEnabled(true);
        return tenantModuleRepository.save(tenantModule);
    }

    @Transactional
    @CacheEvict(value = "tenant-modules", key = "#tenantId")
    public void disableModule(Long tenantId, String moduleCode) {
        tenantModuleRepository.findByTenantIdAndModuleCode(tenantId, moduleCode)
                .ifPresent(tm -> {
                    tm.setEnabled(false);
                    tenantModuleRepository.save(tm);
                });
    }

    @Transactional
    @CacheEvict(value = "tenant-modules", key = "#tenantId")
    public void updateModuleSettings(Long tenantId, String moduleCode, Map<String, String> settings) {
        TenantModule tenantModule = tenantModuleRepository.findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseThrow(() -> ApiException.notFound("Module not enabled for tenant"));

        tenantModule.getSettings().putAll(settings);
        tenantModuleRepository.save(tenantModule);
    }

    // Super admin methods
    @Transactional
    public Module createModule(String code, String name, String description, String icon) {
        if (moduleRepository.existsByCode(code)) {
            throw ApiException.badRequest("Module code already exists");
        }

        Module module = new Module();
        module.setCode(code);
        module.setName(name);
        module.setDescription(description);
        module.setIcon(icon);
        module.setEnabled(true);

        return moduleRepository.save(module);
    }

    @Transactional
    public void toggleModuleGlobally(Long moduleId, boolean enabled) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> ApiException.notFound("Module not found"));

        module.setEnabled(enabled);
        moduleRepository.save(module);
    }
}

