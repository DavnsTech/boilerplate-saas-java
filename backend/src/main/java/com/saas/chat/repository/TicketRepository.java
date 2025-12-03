package com.saas.chat.repository;

import com.saas.chat.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Page<Ticket> findByTenantIdOrderByCreatedAtDesc(Long tenantId, Pageable pageable);

    Page<Ticket> findByReporterIdOrderByCreatedAtDesc(Long reporterId, Pageable pageable);

    Page<Ticket> findByAssigneeIdOrderByCreatedAtDesc(Long assigneeId, Pageable pageable);

    List<Ticket> findByTenantIdAndStatus(Long tenantId, Ticket.TicketStatus status);

    long countByTenantIdAndStatus(Long tenantId, Ticket.TicketStatus status);
}

