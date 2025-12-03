package com.saas.admin.controller;

import com.saas.admin.entity.Theme;
import com.saas.admin.repository.ThemeRepository;
import com.saas.auth.entity.User;
import com.saas.auth.repository.UserRepository;
import com.saas.billing.entity.Plan;
import com.saas.billing.entity.Subscription;
import com.saas.billing.repository.PlanRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.config.entity.GlobalConfig;
import com.saas.config.repository.GlobalConfigRepository;
import com.saas.module.entity.Module;
import com.saas.module.entity.TenantModule;
import com.saas.module.repository.ModuleRepository;
import com.saas.module.repository.TenantModuleRepository;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import com.saas.core.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STAFF_GLOBAL')")
public class AdminDashboardController {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ModuleRepository moduleRepository;
    private final TenantModuleRepository tenantModuleRepository;
    private final ThemeRepository themeRepository;
    private final GlobalConfigRepository globalConfigRepository;

    public AdminDashboardController(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            PlanRepository planRepository,
            SubscriptionRepository subscriptionRepository,
            ModuleRepository moduleRepository,
            TenantModuleRepository tenantModuleRepository,
            ThemeRepository themeRepository,
            GlobalConfigRepository globalConfigRepository
    ) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.moduleRepository = moduleRepository;
        this.tenantModuleRepository = tenantModuleRepository;
        this.themeRepository = themeRepository;
        this.globalConfigRepository = globalConfigRepository;
    }

    // ========== DASHBOARD STATS ==========
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalTenants = tenantRepository.count();
        long activeUsers = userRepository.count();
        BigDecimal mrr = calculateMRR();
        long activeSubscriptions = subscriptionRepository.countByStatus(Subscription.SubscriptionStatus.ACTIVE);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTenants", totalTenants);
        stats.put("activeUsers", activeUsers);
        stats.put("mrr", mrr);
        stats.put("activeSubscriptions", activeSubscriptions);
        return ResponseEntity.ok(stats);
    }

    private BigDecimal calculateMRR() {
        return subscriptionRepository.findAll().stream()
            .filter(s -> s.getStatus() == Subscription.SubscriptionStatus.ACTIVE)
            .map(s -> s.getPlan().getMonthlyPrice())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ========== TENANTS ==========

    @GetMapping("/tenants")
    public ResponseEntity<List<Map<String, Object>>> getTenants() {
        List<Map<String, Object>> result = tenantRepository.findAll().stream()
            .map(this::mapTenant)
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> mapTenant(Tenant t) {
        long userCount = userRepository.countByTenantId(t.getId());
        Optional<Subscription> sub = subscriptionRepository.findByTenantId(t.getId());
        BigDecimal mrr = sub.map(s -> s.getPlan().getMonthlyPrice()).orElse(BigDecimal.ZERO);
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("name", t.getName());
        map.put("slug", t.getSlug());
        map.put("plan", t.getPlanCode());
        map.put("users", userCount);
        map.put("mrr", mrr);
        map.put("status", t.isActive() ? "active" : "inactive");
        return map;
    }

    // ========== USERS ==========

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers() {
        List<Map<String, Object>> result = userRepository.findAll().stream()
            .map(this::mapUser)
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> mapUser(User u) {
        String tenantName = u.getTenantId() != null 
            ? tenantRepository.findById(u.getTenantId()).map(Tenant::getName).orElse("Unknown")
            : "Global";
        
        String role = u.getRoles().stream()
            .findFirst()
            .map(r -> r.getName().replace("ROLE_", ""))
            .orElse("USER");

        Map<String, Object> map = new HashMap<>();
        map.put("id", u.getId());
        map.put("email", u.getEmail());
        map.put("name", u.getFullName());
        map.put("role", role);
        map.put("tenant", tenantName);
        map.put("lastLoginAt", u.getLastLoginAt() != null ? u.getLastLoginAt().toString() : null);
        return map;
    }

    // ========== PLANS / BILLING ==========

    @GetMapping("/plans")
    public ResponseEntity<List<Map<String, Object>>> getPlans() {
        List<Map<String, Object>> result = planRepository.findAll().stream()
            .map(this::mapPlan)
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> mapPlan(Plan p) {
        long activeCount = subscriptionRepository.countByPlanIdAndStatus(p.getId(), Subscription.SubscriptionStatus.ACTIVE);
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("name", p.getDisplayName());
        map.put("price", p.getMonthlyPrice());
        map.put("interval", "month");
        map.put("features", new ArrayList<>(p.getFeatures().entrySet().stream()
            .map(e -> e.getKey() + ": " + e.getValue())
            .toList()));
        map.put("active", activeCount);
        return map;
    }

    // ========== MODULES ==========

    @GetMapping("/modules")
    public ResponseEntity<List<Map<String, Object>>> getModules() {
        List<Map<String, Object>> result = moduleRepository.findAll().stream()
            .map(this::mapModule)
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> mapModule(Module m) {
        Map<String, Object> map = new HashMap<>();
        map.put("code", m.getCode());
        map.put("name", m.getName());
        map.put("description", m.getDescription());
        map.put("enabled", m.isEnabled());
        return map;
    }

    @PutMapping("/modules/{code}/toggle")
    @Transactional
    public ResponseEntity<Map<String, Object>> toggleModule(@PathVariable String code) {
        Module module = moduleRepository.findByCode(code)
            .orElseThrow(() -> new ApiException("Module not found", HttpStatus.NOT_FOUND));
        module.setEnabled(!module.isEnabled());
        moduleRepository.save(module);
        return ResponseEntity.ok(mapModule(module));
    }

    // ========== THEMES ==========

    @GetMapping("/themes")
    public ResponseEntity<List<Map<String, Object>>> getThemes() {
        List<Map<String, Object>> result = themeRepository.findAll().stream()
            .map(this::mapTheme)
            .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> mapTheme(Theme t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("name", t.getName());
        map.put("code", t.getCode());
        map.put("primary", t.getColors().getOrDefault("primary", "#3b82f6"));
        map.put("secondary", t.getColors().getOrDefault("secondary", "#8b5cf6"));
        map.put("isDefault", t.getIsDefault());
        return map;
    }

    @PutMapping("/themes/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> updateTheme(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Theme theme = themeRepository.findById(id)
            .orElseThrow(() -> new ApiException("Theme not found", HttpStatus.NOT_FOUND));
        
        if (body.containsKey("name")) theme.setName((String) body.get("name"));
        if (body.containsKey("primary")) {
            theme.getColors().put("primary", (String) body.get("primary"));
        }
        if (body.containsKey("secondary")) {
            theme.getColors().put("secondary", (String) body.get("secondary"));
        }
        
        themeRepository.save(theme);
        return ResponseEntity.ok(mapTheme(theme));
    }

    @PostMapping("/themes/{id}/set-default")
    @Transactional
    public ResponseEntity<Map<String, Object>> setDefaultTheme(@PathVariable Long id) {
        // Remove default from current
        themeRepository.findByIsDefaultTrue().ifPresent(t -> {
            t.setIsDefault(false);
            themeRepository.save(t);
        });
        
        // Set new default
        Theme theme = themeRepository.findById(id)
            .orElseThrow(() -> new ApiException("Theme not found", HttpStatus.NOT_FOUND));
        theme.setIsDefault(true);
        themeRepository.save(theme);
        
        return ResponseEntity.ok(mapTheme(theme));
    }

    // ========== SETTINGS ==========

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        Map<String, Object> settings = new HashMap<>();
        
        settings.put("appName", getConfigValue("app.name", "SaaS Boilerplate"));
        settings.put("supportEmail", getConfigValue("app.support.email", "support@saas.io"));
        settings.put("rateLimitingEnabled", Boolean.parseBoolean(getConfigValue("security.rate_limiting", "true")));
        settings.put("debugMode", Boolean.parseBoolean(getConfigValue("logging.debug", "false")));
        settings.put("smtpHost", getConfigValue("smtp.host", "smtp.example.com"));
        settings.put("smtpPort", Integer.parseInt(getConfigValue("smtp.port", "587")));
        
        return ResponseEntity.ok(settings);
    }

    @PutMapping("/settings")
    @Transactional
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> body) {
        if (body.containsKey("appName")) {
            setConfigValue("app.name", body.get("appName").toString());
        }
        if (body.containsKey("supportEmail")) {
            setConfigValue("app.support.email", body.get("supportEmail").toString());
        }
        if (body.containsKey("rateLimitingEnabled")) {
            setConfigValue("security.rate_limiting", body.get("rateLimitingEnabled").toString());
        }
        if (body.containsKey("debugMode")) {
            setConfigValue("logging.debug", body.get("debugMode").toString());
        }
        if (body.containsKey("smtpHost")) {
            setConfigValue("smtp.host", body.get("smtpHost").toString());
        }
        if (body.containsKey("smtpPort")) {
            setConfigValue("smtp.port", body.get("smtpPort").toString());
        }
        
        return getSettings();
    }

    private String getConfigValue(String key, String defaultValue) {
        return globalConfigRepository.findByKey(key)
            .map(GlobalConfig::getValue)
            .orElse(defaultValue);
    }

    private void setConfigValue(String key, String value) {
        GlobalConfig config = globalConfigRepository.findByKey(key)
            .orElseGet(() -> {
                GlobalConfig c = new GlobalConfig();
                c.setKey(key);
                return c;
            });
        config.setValue(value);
        globalConfigRepository.save(config);
    }
}

