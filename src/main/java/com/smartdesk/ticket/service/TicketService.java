package com.smartdesk.ticket.service;

import com.smartdesk.department.entity.Department;
import com.smartdesk.department.repository.DepartmentRepository;
import com.smartdesk.exception.BadRequestException;
import com.smartdesk.exception.ForbiddenException;
import com.smartdesk.exception.ResourceNotFoundException;
import com.smartdesk.membership.entity.Role;
import com.smartdesk.membership.service.MembershipService;
import com.smartdesk.organization.entity.Organization;
import com.smartdesk.organization.repository.OrganizationRepository;
import com.smartdesk.ticket.dto.CreateTicketRequest;
import com.smartdesk.ticket.dto.TicketResponse;
import com.smartdesk.ticket.dto.UpdateTicketRequest;
import com.smartdesk.ticket.entity.Ticket;
import com.smartdesk.ticket.mapper.TicketMapper;
import com.smartdesk.ticket.repository.TicketRepository;
import com.smartdesk.user.entity.User;
import com.smartdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service handling ticket business logic.
 * Integrates with MembershipService to ensure tenant isolation and RBAC.
 */
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;
    private final MembershipService membershipService;

    @Transactional
    public TicketResponse createTicket(UUID currentUserId, UUID organizationId, CreateTicketRequest request) {
        // 1. Validate membership (must be part of the organization to create a ticket)
        membershipService.validateMembership(currentUserId, organizationId);

        User requester = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        Ticket ticket = ticketMapper.toEntity(request);
        ticket.setRequester(requester);
        ticket.setOrganization(organization);

        // 2. Validate department if provided
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            
            // Department must belong to the same organization
            if (!department.getOrganization().getId().equals(organizationId)) {
                throw new BadRequestException("Department does not belong to the specified organization");
            }
            ticket.setDepartment(department);
        }

        Ticket savedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(savedTicket);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getTicketsByOrganization(UUID currentUserId, UUID organizationId) {
        // 1. Get user role in the organization
        Role userRole = membershipService.getMemberRole(currentUserId, organizationId);

        List<Ticket> tickets;
        
        // 2. RBAC logic: MEMBER can only see their own tickets. Others can see all.
        if (userRole == Role.MEMBER) {
            tickets = ticketRepository.findByOrganizationIdAndRequesterId(organizationId, currentUserId);
        } else {
            tickets = ticketRepository.findByOrganizationId(organizationId);
        }

        return ticketMapper.toResponseList(tickets);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(UUID currentUserId, UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        UUID organizationId = ticket.getOrganization().getId();
        
        // 1. Get user role in the ticket's organization
        Role userRole = membershipService.getMemberRole(currentUserId, organizationId);

        // 2. RBAC logic: MEMBER can only view if they are the requester
        if (userRole == Role.MEMBER && !ticket.getRequester().getId().equals(currentUserId)) {
            throw new ForbiddenException("You do not have permission to view this ticket");
        }

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicket(UUID currentUserId, UUID ticketId, UpdateTicketRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        UUID organizationId = ticket.getOrganization().getId();
        Role userRole = membershipService.getMemberRole(currentUserId, organizationId);

        // RBAC logic: Only OWNER, ADMIN, or AGENT can update tickets (for now)
        if (userRole == Role.MEMBER) {
            throw new ForbiddenException("Only agents and admins can update tickets");
        }

        if (request.getStatus() != null) {
            ticket.setStatus(request.getStatus());
        }

        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }

        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            
            if (!department.getOrganization().getId().equals(organizationId)) {
                throw new BadRequestException("Department does not belong to the ticket's organization");
            }
            ticket.setDepartment(department);
        }

        Ticket updatedTicket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(updatedTicket);
    }
}
