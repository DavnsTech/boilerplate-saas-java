package com.saas.tenant;

import com.saas.tenant.context.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TenantContextTest {

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void set_ShouldStoreTenantId() {
        TenantContext.set(123L);
        assertEquals(123L, TenantContext.get());
    }

    @Test
    void get_WhenNotSet_ShouldReturnNull() {
        assertNull(TenantContext.get());
    }

    @Test
    void clear_ShouldRemoveTenantId() {
        TenantContext.set(456L);
        TenantContext.clear();
        assertNull(TenantContext.get());
    }

    @Test
    void multipleThreads_ShouldHaveIsolatedContexts() throws InterruptedException {
        TenantContext.set(1L);

        Thread thread = new Thread(() -> {
            assertNull(TenantContext.get());
            TenantContext.set(2L);
            assertEquals(2L, TenantContext.get());
        });

        thread.start();
        thread.join();

        assertEquals(1L, TenantContext.get());
    }
}

