package com.smartdesk.ticket.repository;

import com.smartdesk.ticket.entity.Ticket;
import com.smartdesk.ticket.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Ticket entity operations.
 * All queries are scoped by organizationId to enforce tenant isolation.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    List<Ticket> findByOrganizationId(UUID organizationId);

    List<Ticket> findByOrganizationIdAndStatus(UUID organizationId, TicketStatus status);

    List<Ticket> findByRequesterId(UUID requesterId);

    List<Ticket> findByOrganizationIdAndDepartmentId(UUID organizationId, UUID departmentId);

    List<Ticket> findByOrganizationIdAndRequesterId(UUID organizationId, UUID requesterId);
}
