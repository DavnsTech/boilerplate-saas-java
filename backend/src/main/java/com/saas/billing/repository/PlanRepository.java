package com.saas.billing.repository;

import com.saas.billing.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    Optional<Plan> findByName(String name);

    List<Plan> findByActiveOrderBySortOrder(boolean active);

    boolean existsByName(String name);
}

