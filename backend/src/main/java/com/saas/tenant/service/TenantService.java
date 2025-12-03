package com.saas.tenant.service;

import com.saas.core.exception.ApiException;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Cacheable(value = "tenants", key = "#id")
    public Tenant findById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
    }

    @Cacheable(value = "tenants", key = "#slug")
    public Tenant findBySlug(String slug) {
        return tenantRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
    }

    public List<Tenant> findAll() {
        return tenantRepository.findByActiveTrue();
    }

    @Transactional
    @CacheEvict(value = "tenants", allEntries = true)
    public Tenant create(Tenant tenant) {
        if (tenantRepository.existsBySlug(tenant.getSlug())) {
            throw ApiException.conflict("Tenant slug already exists");
        }
        if (tenant.getDomain() != null && tenantRepository.existsByDomain(tenant.getDomain())) {
            throw ApiException.conflict("Tenant domain already exists");
        }
        return tenantRepository.save(tenant);
    }

    @Transactional
    @CacheEvict(value = "tenants", allEntries = true)
    public Tenant update(Long id, Tenant updated) {
        Tenant tenant = findById(id);
        tenant.setName(updated.getName());
        tenant.setDomain(updated.getDomain());
        tenant.setDefaultLocale(updated.getDefaultLocale());
        tenant.setSettings(updated.getSettings());
        return tenantRepository.save(tenant);
    }

    @Transactional
    @CacheEvict(value = "tenants", allEntries = true)
    public void delete(Long id) {
        Tenant tenant = findById(id);
        tenant.softDelete();
        tenant.setActive(false);
        tenantRepository.save(tenant);
    }
}

