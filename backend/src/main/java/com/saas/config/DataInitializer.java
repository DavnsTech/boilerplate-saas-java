package com.saas.config;

import com.saas.admin.entity.Theme;
import com.saas.admin.repository.ThemeRepository;
import com.saas.auth.entity.Role;
import com.saas.auth.entity.User;
import com.saas.auth.repository.RoleRepository;
import com.saas.auth.repository.UserRepository;
import com.saas.billing.entity.Plan;
import com.saas.billing.entity.Subscription;
import com.saas.billing.repository.PlanRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.module.entity.Module;
import com.saas.module.entity.TenantModule;
import com.saas.module.repository.ModuleRepository;
import com.saas.module.repository.TenantModuleRepository;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@Profile("h2")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ModuleRepository moduleRepository;
    private final TenantModuleRepository tenantModuleRepository;
    private final ThemeRepository themeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PlanRepository planRepository,
            SubscriptionRepository subscriptionRepository,
            ModuleRepository moduleRepository,
            TenantModuleRepository tenantModuleRepository,
            ThemeRepository themeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.moduleRepository = moduleRepository;
        this.tenantModuleRepository = tenantModuleRepository;
        this.themeRepository = themeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing demo data for H2 database...");

        // Create roles
        Role superAdmin = createRole("ROLE_SUPER_ADMIN", "Super Administrator");
        Role staffGlobal = createRole("ROLE_STAFF_GLOBAL", "Global Staff");
        Role tenantAdmin = createRole("ROLE_TENANT_ADMIN", "Tenant Administrator");
        Role tenantStaff = createRole("ROLE_TENANT_STAFF", "Tenant Staff");
        Role tenantUser = createRole("ROLE_TENANT_USER", "Tenant User");

        // Create plans
        Plan starter = createPlan("starter", "Starter", new BigDecimal("49"), 
            Map.of("users", "5", "storage", "1GB", "support", "Email"));
        Plan pro = createPlan("pro", "Pro", new BigDecimal("299"),
            Map.of("users", "50", "storage", "10GB", "support", "Priority", "api", "true"));
        Plan business = createPlan("business", "Business", new BigDecimal("599"),
            Map.of("users", "unlimited", "storage", "100GB", "support", "24/7", "api", "true", "sso", "true"));

        // Create modules
        Module chat = createModule("chat", "Chat", "Real-time messaging between users");
        Module tickets = createModule("tickets", "Tickets", "Support ticket system with SLA");
        Module wiki = createModule("wiki", "Wiki", "Knowledge base for staff");
        Module cms = createModule("cms", "CMS Pages", "Custom pages builder");
        Module notes = createModule("notes", "Notes", "Customer notes for staff");
        Module sso = createModule("sso", "SSO", "Single Sign-On per tenant");

        // Create tenants
        Tenant acme = createTenant("acme", "Acme Corp", "pro");
        Tenant techstart = createTenant("techstart", "TechStart", "business");
        Tenant devhouse = createTenant("devhouse", "DevHouse", "starter");
        Tenant cloudbase = createTenant("cloudbase", "CloudBase", "pro");
        Tenant dataflow = createTenant("dataflow", "DataFlow", "business");

        // Create subscriptions
        createSubscription(acme, pro);
        createSubscription(techstart, business);
        createSubscription(devhouse, starter);
        createSubscription(cloudbase, pro);
        createSubscription(dataflow, business);

        // Enable modules for tenants
        enableModule(acme, chat);
        enableModule(acme, tickets);
        enableModule(acme, cms);
        enableModule(techstart, chat);
        enableModule(techstart, tickets);
        enableModule(techstart, wiki);
        enableModule(techstart, cms);
        enableModule(techstart, sso);
        enableModule(devhouse, tickets);
        enableModule(cloudbase, chat);
        enableModule(cloudbase, tickets);
        enableModule(cloudbase, cms);

        // Create themes
        createTheme("default", "Default Blue", "#3b82f6", "#8b5cf6", true);
        createTheme("forest", "Forest Green", "#22c55e", "#14b8a6", false);
        createTheme("sunset", "Sunset Orange", "#f97316", "#ef4444", false);
        createTheme("royal", "Royal Purple", "#8b5cf6", "#ec4899", false);

        // Create users - DEV ONLY passwords, change in production
        String devPassword = System.getenv().getOrDefault("DEV_PASSWORD", "Demo@2024!");
        createUser("super@admin.com", "Super", "Admin", null, Set.of(superAdmin), devPassword);
        createUser("support@saas.io", "Support", "Staff", null, Set.of(staffGlobal), devPassword);
        createUser("admin@acme.com", "John", "Doe", acme.getId(), Set.of(tenantAdmin), devPassword);
        createUser("jane@techstart.com", "Jane", "Smith", techstart.getId(), Set.of(tenantUser), devPassword);
        createUser("bob@devhouse.com", "Bob", "Wilson", devhouse.getId(), Set.of(tenantStaff), devPassword);
        createUser("alice@cloudbase.com", "Alice", "Brown", cloudbase.getId(), Set.of(tenantAdmin), devPassword);
        createUser("charlie@dataflow.com", "Charlie", "Davis", dataflow.getId(), Set.of(tenantUser), devPassword);

        log.info("Demo data initialization complete!");
    }

    private void createTheme(String code, String name, String primary, String secondary, boolean isDefault) {
        if (themeRepository.findByCode(code).isEmpty()) {
            Theme theme = new Theme();
            theme.setCode(code);
            theme.setName(name);
            theme.setIsDefault(isDefault);
            theme.setColors(new HashMap<>(Map.of("primary", primary, "secondary", secondary)));
            themeRepository.save(theme);
        }
    }

    private Role createRole(String code, String displayName) {
        return roleRepository.findByCode(code).orElseGet(() -> {
            Role role = new Role();
            role.setCode(code);
            role.setName(displayName);
            role.setDescription(displayName);
            role.setSystem(true);
            return roleRepository.save(role);
        });
    }

    private Plan createPlan(String name, String displayName, BigDecimal price, Map<String, String> features) {
        return planRepository.findByName(name).orElseGet(() -> {
            Plan plan = new Plan();
            plan.setName(name);
            plan.setDisplayName(displayName);
            plan.setMonthlyPrice(price);
            plan.setYearlyPrice(price.multiply(new BigDecimal("10")));
            plan.setFeatures(new HashMap<>(features));
            plan.setActive(true);
            return planRepository.save(plan);
        });
    }

    private Module createModule(String code, String name, String description) {
        return moduleRepository.findByCode(code).orElseGet(() -> {
            Module module = new Module();
            module.setCode(code);
            module.setName(name);
            module.setDescription(description);
            module.setEnabled(true);
            return moduleRepository.save(module);
        });
    }

    private Tenant createTenant(String slug, String name, String planCode) {
        return tenantRepository.findBySlug(slug).orElseGet(() -> {
            Tenant tenant = new Tenant();
            tenant.setSlug(slug);
            tenant.setName(name);
            tenant.setPlanCode(planCode);
            tenant.setActive(true);
            return tenantRepository.save(tenant);
        });
    }

    private void createSubscription(Tenant tenant, Plan plan) {
        if (subscriptionRepository.findByTenantId(tenant.getId()).isEmpty()) {
            Subscription sub = new Subscription();
            sub.setTenantId(tenant.getId());
            sub.setPlan(plan);
            sub.setStatus(Subscription.SubscriptionStatus.ACTIVE);
            sub.setCurrentPeriodStart(LocalDateTime.now().minusDays(15));
            sub.setCurrentPeriodEnd(LocalDateTime.now().plusDays(15));
            subscriptionRepository.save(sub);
        }
    }

    private void enableModule(Tenant tenant, Module module) {
        if (tenantModuleRepository.findByTenantIdAndModuleCode(tenant.getId(), module.getCode()).isEmpty()) {
            TenantModule tm = new TenantModule();
            tm.setTenantId(tenant.getId());
            tm.setModule(module);
            tm.setEnabled(true);
            tenantModuleRepository.save(tm);
        }
    }

    private void createUser(String email, String firstName, String lastName, Long tenantId, Set<Role> roles, String password) {
        if (userRepository.findByEmail(email).isEmpty()) {
            User user = new User();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setTenantId(tenantId);
            user.setRoles(roles);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setActive(true);
            user.setEmailVerified(true);
            user.setLastLoginAt(Instant.now().minus((long)(Math.random() * 48), ChronoUnit.HOURS));
            userRepository.save(user);
        }
    }
}

