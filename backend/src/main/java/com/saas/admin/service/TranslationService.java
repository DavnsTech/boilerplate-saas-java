package com.saas.admin.service;

import com.saas.admin.entity.Translation;
import com.saas.admin.repository.TranslationRepository;
import com.saas.tenant.context.TenantContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TranslationService {

    private final TranslationRepository translationRepository;

    public TranslationService(TranslationRepository translationRepository) {
        this.translationRepository = translationRepository;
    }

    @Cacheable(value = "translations", key = "#locale + '-global'")
    public Map<String, String> getGlobalTranslations(String locale) {
        List<Translation> translations = translationRepository.findByLocaleAndTenantIdIsNull(locale);
        return toMap(translations);
    }

    @Cacheable(value = "translations", key = "#locale + '-' + #tenantId")
    public Map<String, String> getTenantTranslations(String locale, Long tenantId) {
        Map<String, String> global = getGlobalTranslations(locale);
        List<Translation> tenantTranslations = translationRepository.findByLocaleAndTenantId(locale, tenantId);

        Map<String, String> merged = new HashMap<>(global);
        tenantTranslations.forEach(t -> merged.put(t.getKey(), t.getValue()));

        return merged;
    }

    public Map<String, String> getTranslationsForCurrentContext(String locale) {
        Long tenantId = TenantContext.get();
        if (tenantId != null) {
            return getTenantTranslations(locale, tenantId);
        }
        return getGlobalTranslations(locale);
    }

    public List<String> getAvailableLocales() {
        return translationRepository.findAllLocales();
    }

    public List<String> getNamespaces() {
        return translationRepository.findAllNamespaces();
    }

    @Transactional
    @CacheEvict(value = "translations", allEntries = true)
    public Translation setTranslation(String locale, String key, String value, String namespace, Long tenantId) {
        Translation translation;

        if (tenantId != null) {
            translation = translationRepository.findByLocaleAndKeyAndTenantId(locale, key, tenantId)
                    .orElseGet(Translation::new);
            translation.setTenantId(tenantId);
        } else {
            translation = translationRepository.findByLocaleAndKeyAndTenantIdIsNull(locale, key)
                    .orElseGet(Translation::new);
        }

        translation.setLocale(locale);
        translation.setKey(key);
        translation.setValue(value);
        translation.setNamespace(namespace);

        return translationRepository.save(translation);
    }

    @Transactional
    @CacheEvict(value = "translations", allEntries = true)
    public void bulkSetTranslations(String locale, Map<String, String> translations, String namespace, Long tenantId) {
        translations.forEach((key, value) -> setTranslation(locale, key, value, namespace, tenantId));
    }

    @Transactional
    @CacheEvict(value = "translations", allEntries = true)
    public void deleteTranslation(Long id) {
        translationRepository.deleteById(id);
    }

    private Map<String, String> toMap(List<Translation> translations) {
        Map<String, String> map = new HashMap<>();
        translations.forEach(t -> map.put(t.getKey(), t.getValue()));
        return map;
    }
}

