package com.saas.tenant.service;

import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class TenantResolver {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    private static final String TENANT_SLUG_HEADER = "X-Tenant";

    private final TenantRepository tenantRepository;

    public TenantResolver(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Long resolve(HttpServletRequest request) {
        Long tenantId = resolveFromHeader(request);
        if (tenantId != null) return tenantId;

        tenantId = resolveFromSlugHeader(request);
        if (tenantId != null) return tenantId;

        tenantId = resolveFromSubdomain(request);
        if (tenantId != null) return tenantId;

        tenantId = resolveFromPath(request);
        return tenantId;
    }

    private Long resolveFromHeader(HttpServletRequest request) {
        String header = request.getHeader(TENANT_HEADER);
        if (header != null && !header.isBlank()) {
            try {
                return Long.parseLong(header);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Long resolveFromSlugHeader(HttpServletRequest request) {
        String slug = request.getHeader(TENANT_SLUG_HEADER);
        if (slug != null && !slug.isBlank()) {
            return tenantRepository.findBySlugAndActiveTrue(slug)
                    .map(Tenant::getId)
                    .orElse(null);
        }
        return null;
    }

    private Long resolveFromSubdomain(HttpServletRequest request) {
        String host = request.getServerName();
        if (host == null) return null;

        String[] parts = host.split("\\.");
        if (parts.length >= 3) {
            String subdomain = parts[0];
            if (!subdomain.equals("www") && !subdomain.equals("api")) {
                return tenantRepository.findBySlugAndActiveTrue(subdomain)
                        .map(Tenant::getId)
                        .orElse(null);
            }
        }
        return null;
    }

    private Long resolveFromPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/api/v1/t/")) {
            String[] parts = path.split("/");
            if (parts.length > 4) {
                String slug = parts[4];
                return tenantRepository.findBySlugAndActiveTrue(slug)
                        .map(Tenant::getId)
                        .orElse(null);
            }
        }
        return null;
    }
}

