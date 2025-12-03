package com.saas.sso.service;

import com.saas.auth.repository.UserRepository;
import com.saas.core.exception.ApiException;
import com.saas.sso.dto.SsoConfigDto;
import com.saas.sso.entity.SsoConfiguration;
import com.saas.sso.repository.SsoConfigurationRepository;
import com.saas.tenant.repository.TenantRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SsoService {

    private final SsoConfigurationRepository ssoConfigRepository;
    private final EncryptionService encryptionService;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    public SsoService(SsoConfigurationRepository ssoConfigRepository,
                      EncryptionService encryptionService,
                      UserRepository userRepository,
                      TenantRepository tenantRepository) {
        this.ssoConfigRepository = ssoConfigRepository;
        this.encryptionService = encryptionService;
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
    }

    @Cacheable(value = "sso-configs", key = "#tenantId")
    public List<SsoConfiguration> getEnabledConfigs(Long tenantId) {
        return ssoConfigRepository.findByTenantIdAndIsEnabled(tenantId, true);
    }

    public List<SsoConfiguration> getAllConfigs(Long tenantId) {
        return ssoConfigRepository.findByTenantId(tenantId);
    }

    public List<Long> findTenantsByEmail(String email) {
        String domain = email.substring(email.indexOf("@") + 1);
        return userRepository.findByEmailDomain(domain).stream()
                .map(u -> u.getTenantId())
                .distinct()
                .toList();
    }

    @Transactional
    @CacheEvict(value = "sso-configs", key = "#tenantId")
    public SsoConfiguration createOrUpdateConfig(Long tenantId, SsoConfigDto dto) {
        SsoConfiguration config = ssoConfigRepository
                .findByTenantIdAndProvider(tenantId, dto.provider())
                .orElseGet(SsoConfiguration::new);

        config.setTenantId(tenantId);
        config.setProvider(dto.provider());
        config.setClientId(dto.clientId());

        if (dto.clientSecret() != null && !dto.clientSecret().isBlank()) {
            config.setClientSecretEncrypted(encryptionService.encrypt(dto.clientSecret()));
        }

        config.setAuthorizationUri(dto.authorizationUri());
        config.setTokenUri(dto.tokenUri());
        config.setUserInfoUri(dto.userInfoUri());
        config.setJwkSetUri(dto.jwkSetUri());
        config.setScopes(dto.scopes());
        config.setIsEnabled(dto.isEnabled());

        return ssoConfigRepository.save(config);
    }

    @Transactional
    @CacheEvict(value = "sso-configs", key = "#tenantId")
    public void deleteConfig(Long tenantId, Long configId) {
        SsoConfiguration config = ssoConfigRepository.findById(configId)
                .orElseThrow(() -> ApiException.notFound("SSO config not found"));

        if (!config.getTenantId().equals(tenantId)) {
            throw ApiException.forbidden("Not authorized");
        }

        ssoConfigRepository.delete(config);
    }

    public String getDecryptedSecret(SsoConfiguration config) {
        return encryptionService.decrypt(config.getClientSecretEncrypted());
    }
}

