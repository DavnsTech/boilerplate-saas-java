package com.saas.setup;

import com.saas.auth.entity.Role;
import com.saas.auth.entity.User;
import com.saas.auth.repository.RoleRepository;
import com.saas.auth.repository.UserRepository;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/setup")
public class SetupController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    public SetupController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          TenantRepository tenantRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/initial")
    public ResponseEntity<Map<String, Object>> initialSetup(@RequestBody SetupRequest request) {
        if (userRepository.count() > 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Setup already completed"));
        }

        Tenant defaultTenant = new Tenant();
        defaultTenant.setSlug("default");
        defaultTenant.setName("Default Tenant");
        defaultTenant.setPlanCode("FREE");
        tenantRepository.save(defaultTenant);

        Role superAdminRole = roleRepository.findByCode("SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("SUPER_ADMIN role not found - run database migrations"));

        User admin = new User();
        admin.setEmail(request.email());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setFirstName("Super");
        admin.setLastName("Admin");
        admin.setEmailVerified(true);
        admin.setRoles(Set.of(superAdminRole));
        userRepository.save(admin);

        return ResponseEntity.ok(Map.of(
            "message", "Setup completed",
            "adminEmail", request.email(),
            "tenantSlug", "default"
        ));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        boolean initialized = userRepository.count() > 0;
        return ResponseEntity.ok(Map.of("initialized", initialized));
    }

    public record SetupRequest(String email, String password) {}
}

