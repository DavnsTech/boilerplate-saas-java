package com.saas.metrics.service;

import com.saas.auth.repository.UserRepository;
import com.saas.billing.repository.InvoiceRepository;
import com.saas.billing.repository.SubscriptionRepository;
import com.saas.metrics.dto.*;
import com.saas.tenant.repository.TenantRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MetricsService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;

    public MetricsService(TenantRepository tenantRepository,
                          UserRepository userRepository,
                          SubscriptionRepository subscriptionRepository,
                          InvoiceRepository invoiceRepository) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public DashboardMetrics getDashboardMetrics() {
        long totalTenants = tenantRepository.count();
        long totalUsers = userRepository.count();
        long activeSubscriptions = subscriptionRepository.count();

        BigDecimal totalRevenue = invoiceRepository.findAll().stream()
                .filter(i -> i.getAmountPaid() != null)
                .map(i -> i.getAmountPaid())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardMetrics(
                totalTenants,
                totalUsers,
                activeSubscriptions,
                totalRevenue
        );
    }

    public List<RevenueDataPoint> getRevenueOverTime(int days) {
        LocalDateTime start = LocalDateTime.now().minusDays(days);
        List<RevenueDataPoint> data = new ArrayList<>();

        Map<LocalDate, BigDecimal> revenueByDay = new LinkedHashMap<>();
        for (int i = days; i >= 0; i--) {
            revenueByDay.put(LocalDate.now().minusDays(i), BigDecimal.ZERO);
        }

        invoiceRepository.findAll().stream()
                .filter(i -> i.getPaidAt() != null && i.getPaidAt().isAfter(start))
                .forEach(invoice -> {
                    LocalDate date = invoice.getPaidAt().toLocalDate();
                    revenueByDay.merge(date, invoice.getAmountPaid(), BigDecimal::add);
                });

        revenueByDay.forEach((date, amount) ->
                data.add(new RevenueDataPoint(date.toString(), amount))
        );

        return data;
    }

    public List<TenantGrowthPoint> getTenantGrowth(int days) {
        List<TenantGrowthPoint> data = new ArrayList<>();

        Map<LocalDate, Long> countByDay = new LinkedHashMap<>();
        for (int i = days; i >= 0; i--) {
            countByDay.put(LocalDate.now().minusDays(i), 0L);
        }

        tenantRepository.findAll().stream()
                .filter(t -> t.getCreatedAt() != null)
                .forEach(tenant -> {
                    LocalDate date = tenant.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                    if (countByDay.containsKey(date)) {
                        countByDay.merge(date, 1L, Long::sum);
                    }
                });

        long cumulative = tenantRepository.count() - countByDay.values().stream().mapToLong(Long::longValue).sum();
        for (Map.Entry<LocalDate, Long> entry : countByDay.entrySet()) {
            cumulative += entry.getValue();
            data.add(new TenantGrowthPoint(entry.getKey().toString(), cumulative));
        }

        return data;
    }

    public PlanDistribution getPlanDistribution() {
        Map<String, Long> distribution = new HashMap<>();

        subscriptionRepository.findAll().forEach(sub -> {
            String planName = sub.getPlan().getName();
            distribution.merge(planName, 1L, Long::sum);
        });

        return new PlanDistribution(distribution);
    }

    public TenantMetrics getTenantMetrics(Long tenantId) {
        long userCount = userRepository.countByTenantId(tenantId);

        BigDecimal revenue = invoiceRepository.findAll().stream()
                .filter(i -> i.getTenantId().equals(tenantId) && i.getAmountPaid() != null)
                .map(i -> i.getAmountPaid())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TenantMetrics(userCount, revenue);
    }
}

