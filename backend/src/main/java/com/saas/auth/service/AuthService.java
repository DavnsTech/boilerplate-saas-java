package com.saas.auth.service;

import com.saas.auth.dto.AuthRequest;
import com.saas.auth.dto.AuthResponse;
import com.saas.auth.dto.RegisterRequest;
import com.saas.auth.entity.Role;
import com.saas.auth.entity.User;
import com.saas.auth.repository.RoleRepository;
import com.saas.auth.repository.UserRepository;
import com.saas.auth.security.JwtService;
import com.saas.core.exception.ApiException;
import com.saas.tenant.entity.Tenant;
import com.saas.tenant.repository.TenantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Set;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       TenantRepository tenantRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findActiveByEmail(request.email())
                .orElseThrow(() -> ApiException.unauthorized("Invalid credentials"));

        if (user.isLocked()) {
            throw ApiException.unauthorized("Account is locked");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockedUntil(Instant.now().plusSeconds(900));
                log.warn("Account locked: email={}", user.getEmail());
            }
            userRepository.save(user);
            log.warn("Login failed: email={}, attempts={}", request.email(), user.getFailedLoginAttempts());
            throw ApiException.unauthorized("Invalid credentials");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        log.info("Login successful: userId={}, email={}", user.getId(), user.getEmail());

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("Email already registered");
        }

        Long tenantId = null;
        if (request.tenantSlug() != null && !request.tenantSlug().isBlank()) {
            Tenant tenant = tenantRepository.findBySlugAndActiveTrue(request.tenantSlug())
                    .orElseThrow(() -> ApiException.notFound("Tenant not found"));
            tenantId = tenant.getId();
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setTenantId(tenantId);

        Role defaultRole = roleRepository.findByCode("TENANT_USER")
                .orElseGet(() -> roleRepository.findByCode("USER").orElse(null));
        if (defaultRole != null) {
            user.setRoles(Set.of(defaultRole));
        }

        userRepository.save(user);
        log.info("User registered: email={}, tenantId={}", user.getEmail(), tenantId);

        return generateAuthResponse(user);
    }

    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isRefreshToken(refreshToken)) {
            throw ApiException.unauthorized("Invalid refresh token");
        }

        Long userId = jwtService.getUserIdFromToken(refreshToken);
        if (userId == null) {
            throw ApiException.unauthorized("Invalid refresh token");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User not found"));

        if (!user.isActive() || user.isLocked()) {
            throw ApiException.unauthorized("Account is not active");
        }

        return generateAuthResponse(user);
    }

    private AuthResponse generateAuthResponse(User user) {
        String primaryRole = user.getRoles().stream()
                .findFirst()
                .map(Role::getCode)
                .orElse("USER");

        String accessToken = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getTenantId(),
                primaryRole
        );

        String refreshToken = jwtService.generateRefreshToken(user.getId());

        return new AuthResponse(
                accessToken,
                refreshToken,
                new AuthResponse.UserDto(
                        user.getId(),
                        user.getEmail(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getTenantId(),
                        primaryRole
                )
        );
    }
}

