package com.saas.billing;

import com.saas.billing.entity.Plan;
import com.saas.billing.repository.PlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PlanServiceTest {

    @Autowired
    private PlanRepository planRepository;

    @BeforeEach
    void setUp() {
        planRepository.deleteAll();
    }

    @Test
    void createPlan_ShouldPersist() {
        Plan plan = new Plan();
        plan.setName("starter");
        plan.setDisplayName("Starter Plan");
        plan.setMonthlyPrice(new BigDecimal("9.99"));
        plan.setActive(true);

        Plan saved = planRepository.save(plan);

        assertNotNull(saved.getId());
        assertEquals("starter", saved.getName());
    }

    @Test
    void findByActive_ShouldReturnOnlyActivePlans() {
        Plan active = new Plan();
        active.setName("active");
        active.setDisplayName("Active");
        active.setMonthlyPrice(BigDecimal.TEN);
        active.setActive(true);
        active.setSortOrder(1);

        Plan inactive = new Plan();
        inactive.setName("inactive");
        inactive.setDisplayName("Inactive");
        inactive.setMonthlyPrice(BigDecimal.TEN);
        inactive.setActive(false);
        inactive.setSortOrder(2);

        planRepository.save(active);
        planRepository.save(inactive);

        List<Plan> activePlans = planRepository.findByActiveOrderBySortOrder(true);

        assertEquals(1, activePlans.size());
        assertEquals("active", activePlans.get(0).getName());
    }

    @Test
    void findByName_ShouldReturnCorrectPlan() {
        Plan plan = new Plan();
        plan.setName("premium");
        plan.setDisplayName("Premium");
        plan.setMonthlyPrice(new BigDecimal("29.99"));
        plan.setActive(true);

        planRepository.save(plan);

        assertTrue(planRepository.findByName("premium").isPresent());
        assertFalse(planRepository.findByName("nonexistent").isPresent());
    }
}

