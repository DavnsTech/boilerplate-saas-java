package com.saas.admin;

import com.saas.admin.controller.AdminDashboardController;
import com.saas.admin.repository.ThemeRepository;
import com.saas.auth.repository.UserRepository;
import com.saas.billing.repository.PlanRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.config.repository.GlobalConfigRepository;
import com.saas.module.repository.ModuleRepository;
import com.saas.module.repository.TenantModuleRepository;
import com.saas.tenant.repository.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ========== Stats Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getStats_asSuperAdmin_shouldReturnStats() throws Exception {
        mockMvc.perform(get("/admin/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalTenants").exists())
            .andExpect(jsonPath("$.activeUsers").exists())
            .andExpect(jsonPath("$.mrr").exists())
            .andExpect(jsonPath("$.activeSubscriptions").exists());
    }

    @Test
    void getStats_unauthenticated_shouldReturn401Or403() throws Exception {
        mockMvc.perform(get("/admin/stats"))
            .andExpect(status().is4xxClientError());
    }

    @Test
    @WithMockUser(roles = "TENANT_USER")
    void getStats_asTenantUser_shouldReturn403() throws Exception {
        mockMvc.perform(get("/admin/stats"))
            .andExpect(status().isForbidden());
    }

    // ========== Tenants Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getTenants_asSuperAdmin_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/tenants"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "STAFF_GLOBAL")
    void getTenants_asStaffGlobal_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/tenants"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    // ========== Users Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getUsers_asSuperAdmin_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    // ========== Plans Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getPlans_asSuperAdmin_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/plans"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    // ========== Modules Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getModules_asSuperAdmin_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/modules"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    // ========== Themes Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getThemes_asSuperAdmin_shouldReturnList() throws Exception {
        mockMvc.perform(get("/admin/themes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    // ========== Settings Tests ==========

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void getSettings_asSuperAdmin_shouldReturnSettings() throws Exception {
        mockMvc.perform(get("/admin/settings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.appName").exists())
            .andExpect(jsonPath("$.supportEmail").exists());
    }

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void updateSettings_asSuperAdmin_shouldUpdateAndReturn() throws Exception {
        String json = """
            {
                "appName": "Test App",
                "supportEmail": "test@example.com"
            }
            """;

        mockMvc.perform(put("/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.appName").value("Test App"))
            .andExpect(jsonPath("$.supportEmail").value("test@example.com"));
    }
}

