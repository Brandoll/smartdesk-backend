package com.smartdesk.membership.service;

import com.smartdesk.exception.ForbiddenException;
import com.smartdesk.membership.entity.Membership;
import com.smartdesk.membership.entity.Role;
import com.smartdesk.membership.repository.MembershipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

/**
 * Service that acts as the central guardian for multi-tenant access control.
 * All operations that access organization-scoped resources MUST validate
 * membership through this service before proceeding.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MembershipService {

    private final MembershipRepository membershipRepository;

    /**
     * Validates that a user belongs to an organization.
     * Throws ForbiddenException if the user is not a member.
     *
     * @param userId         the user's UUID
     * @param organizationId the organization's UUID
     * @return the Membership entity
     * @throws ForbiddenException if the user does not belong to the organization
     */
    @Transactional(readOnly = true)
    public Membership validateMembership(UUID userId, UUID organizationId) {
        return membershipRepository.findByIdUserIdAndIdOrganizationId(userId, organizationId)
                .orElseThrow(() -> {
                    log.warn("Unauthorized tenant access attempt: userId={}, orgId={}", userId, organizationId);
                    return new ForbiddenException(
                            "You do not have access to this organization");
                });
    }

    /**
     * Validates that a user has one of the required roles in the organization.
     *
     * @param userId         the user's UUID
     * @param organizationId the organization's UUID
     * @param allowedRoles   the set of roles that are allowed
     * @return the Membership entity
     * @throws ForbiddenException if the user doesn't have any of the required roles
     */
    @Transactional(readOnly = true)
    public Membership validateRole(UUID userId, UUID organizationId, Set<Role> allowedRoles) {
        Membership membership = validateMembership(userId, organizationId);

        if (!allowedRoles.contains(membership.getRole())) {
            log.warn("Insufficient role: userId={}, orgId={}, role={}, required={}",
                    userId, organizationId, membership.getRole(), allowedRoles);
            throw new ForbiddenException(
                    "You do not have the required role to perform this action");
        }

        return membership;
    }

    /**
     * Gets the user's role in a specific organization.
     *
     * @param userId         the user's UUID
     * @param organizationId the organization's UUID
     * @return the user's Role
     */
    @Transactional(readOnly = true)
    public Role getMemberRole(UUID userId, UUID organizationId) {
        Membership membership = validateMembership(userId, organizationId);
        return membership.getRole();
    }

    /**
     * Checks if a user belongs to an organization without throwing an exception.
     *
     * @param userId         the user's UUID
     * @param organizationId the organization's UUID
     * @return true if the user is a member
     */
    @Transactional(readOnly = true)
    public boolean isMember(UUID userId, UUID organizationId) {
        return membershipRepository.existsByIdUserIdAndIdOrganizationId(userId, organizationId);
    }

}
