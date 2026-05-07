package com.smartdesk.department.service;

import com.smartdesk.department.dto.CreateDepartmentRequest;
import com.smartdesk.department.dto.DepartmentResponse;
import com.smartdesk.department.entity.Department;
import com.smartdesk.department.mapper.DepartmentMapper;
import com.smartdesk.department.repository.DepartmentRepository;
import com.smartdesk.exception.ResourceNotFoundException;
import com.smartdesk.membership.entity.Role;
import com.smartdesk.membership.service.MembershipService;
import com.smartdesk.organization.entity.Organization;
import com.smartdesk.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Service for department management within organizations.
 * All operations validate tenant membership and appropriate roles.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final OrganizationRepository organizationRepository;
    private final MembershipService membershipService;
    private final DepartmentMapper departmentMapper;

    /**
     * Creates a new department within an organization.
     * Only OWNER and ADMIN roles can create departments.
     *
     * @param request the department creation data
     * @param userId  the authenticated user's UUID
     * @return the created department
     */
    @Transactional
    public DepartmentResponse create(CreateDepartmentRequest request, UUID userId) {
        // Validate user has OWNER or ADMIN role in the organization
        membershipService.validateRole(
                userId,
                request.getOrganizationId(),
                Set.of(Role.OWNER, Role.ADMIN)
        );

        Organization organization = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Organization", "id", request.getOrganizationId()));

        Department department = Department.builder()
                .name(request.getName())
                .active(true)
                .organization(organization)
                .build();

        department = departmentRepository.save(department);
        log.info("Department '{}' created in organization '{}' by user {}",
                department.getName(), organization.getName(), userId);

        return departmentMapper.toResponse(department);
    }

    /**
     * Lists all active departments for an organization.
     * Validates the user belongs to the organization.
     *
     * @param organizationId the organization's UUID
     * @param userId         the authenticated user's UUID
     * @return list of active departments
     */
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getByOrganization(UUID organizationId, UUID userId) {
        // Validate user is a member of the organization
        membershipService.validateMembership(userId, organizationId);

        List<Department> departments = departmentRepository.findByOrganizationIdAndActiveTrue(organizationId);
        return departmentMapper.toResponseList(departments);
    }

}
