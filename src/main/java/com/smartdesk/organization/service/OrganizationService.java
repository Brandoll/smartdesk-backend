package com.smartdesk.organization.service;

import com.smartdesk.exception.ResourceNotFoundException;
import com.smartdesk.membership.entity.Membership;
import com.smartdesk.membership.entity.MembershipId;
import com.smartdesk.membership.entity.Role;
import com.smartdesk.membership.repository.MembershipRepository;
import com.smartdesk.organization.dto.CreateOrganizationRequest;
import com.smartdesk.organization.dto.OrganizationResponse;
import com.smartdesk.organization.entity.Organization;
import com.smartdesk.organization.mapper.OrganizationMapper;
import com.smartdesk.organization.repository.OrganizationRepository;
import com.smartdesk.user.entity.User;
import com.smartdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for organization management.
 * Automatically creates an OWNER membership when a new organization is created.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final OrganizationMapper organizationMapper;

    /**
     * Creates a new organization and assigns the creating user as OWNER.
     *
     * @param request the organization creation data
     * @param userId  the authenticated user's UUID
     * @return the created organization
     */
    @Transactional
    public OrganizationResponse create(CreateOrganizationRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Organization organization = organizationMapper.toEntity(request);
        organization.setActive(true);
        organization = organizationRepository.save(organization);

        // Create OWNER membership for the creating user
        Membership membership = Membership.builder()
                .id(new MembershipId(userId, organization.getId()))
                .user(user)
                .organization(organization)
                .role(Role.OWNER)
                .build();
        membershipRepository.save(membership);

        log.info("Organization '{}' created by user {}", organization.getName(), userId);

        return organizationMapper.toResponse(organization);
    }

    /**
     * Lists all organizations the user belongs to.
     *
     * @param userId the authenticated user's UUID
     * @return list of organizations
     */
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getByUser(UUID userId) {
        List<Organization> organizations = organizationRepository.findAllByUserId(userId);
        return organizationMapper.toResponseList(organizations);
    }

}
