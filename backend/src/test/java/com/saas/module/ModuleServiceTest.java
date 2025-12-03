package com.saas.module;

import com.saas.module.entity.Module;
import com.saas.module.entity.TenantModule;
import com.saas.module.repository.ModuleRepository;
import com.saas.module.repository.TenantModuleRepository;
import com.saas.module.service.ModuleService;
import com.saas.tenant.context.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ModuleServiceTest {

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private TenantModuleRepository tenantModuleRepository;

    private Module testModule;

    @BeforeEach
    void setUp() {
        tenantModuleRepository.deleteAll();
        moduleRepository.deleteAll();

        testModule = new Module();
        testModule.setCode("chat");
        testModule.setName("Chat Module");
        testModule.setEnabled(true);
        testModule = moduleRepository.save(testModule);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void enableModule_ShouldCreateTenantModule() {
        Long tenantId = 1L;

        TenantModule result = moduleService.enableModule(tenantId, "chat");

        assertNotNull(result.getId());
        assertTrue(result.getEnabled());
        assertEquals(tenantId, result.getTenantId());
    }

    @Test
    void isModuleEnabled_WhenNotEnabled_ShouldReturnFalse() {
        TenantContext.set(999L);

        boolean enabled = moduleService.isModuleEnabled("chat");

        assertFalse(enabled);
    }

    @Test
    void isModuleEnabled_WhenEnabled_ShouldReturnTrue() {
        Long tenantId = 2L;
        moduleService.enableModule(tenantId, "chat");
        TenantContext.set(tenantId);

        boolean enabled = moduleService.isModuleEnabled("chat");

        assertTrue(enabled);
    }

    @Test
    void disableModule_ShouldSetEnabledFalse() {
        Long tenantId = 3L;
        moduleService.enableModule(tenantId, "chat");

        moduleService.disableModule(tenantId, "chat");

        TenantContext.set(tenantId);
        assertFalse(moduleService.isModuleEnabled("chat"));
    }
}

