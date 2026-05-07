package com.smartdesk.membership.service;

import com.smartdesk.department.entity.Department;
import com.smartdesk.department.repository.DepartmentRepository;
import com.smartdesk.exception.BadRequestException;
import com.smartdesk.exception.ResourceNotFoundException;
import com.smartdesk.membership.dto.InviteMemberRequest;
import com.smartdesk.membership.dto.MemberDetailResponse;
import com.smartdesk.membership.dto.UpdateMemberRequest;
import com.smartdesk.membership.entity.Membership;
import com.smartdesk.membership.entity.MembershipId;
import com.smartdesk.membership.entity.Role;
import com.smartdesk.membership.repository.MembershipRepository;
import com.smartdesk.organization.entity.Organization;
import com.smartdesk.organization.repository.OrganizationRepository;
import com.smartdesk.user.entity.User;
import com.smartdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing organization members (admin panel operations).
 * All mutation operations enforce that the requesting user is OWNER or ADMIN.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMembershipService {

    private final MembershipRepository membershipRepository;
    private final MembershipService membershipService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final DepartmentRepository departmentRepository;

    // ─── LIST ─────────────────────────────────────────────────────────────────

    /**
     * Lists all members of an organization.
     * Requester must be a member of the org (any role can view).
     */
    @Transactional(readOnly = true)
    public List<MemberDetailResponse> listMembers(UUID requesterId, UUID orgId) {
        membershipService.validateMembership(requesterId, orgId);
        return membershipRepository.findAllByOrgIdWithDetails(orgId)
                .stream()
                .map(this::toDetailResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lists members assigned to a specific department.
     * Requester must be a member of the org.
     */
    @Transactional(readOnly = true)
    public List<MemberDetailResponse> listMembersByDepartment(UUID requesterId, UUID orgId, UUID deptId) {
        membershipService.validateMembership(requesterId, orgId);
        validateDepartmentBelongsToOrg(deptId, orgId);
        return membershipRepository.findByOrgAndDepartment(orgId, deptId)
                .stream()
                .map(this::toDetailResponse)
                .collect(Collectors.toList());
    }

    // ─── INVITE ───────────────────────────────────────────────────────────────

    /**
     * Invites an already-registered user into the organization.
     * Only OWNER or ADMIN can invite. ADMIN cannot assign OWNER role.
     *
     * @param requesterId the ID of the user performing the invite
     * @param orgId       the target organization
     * @param request     invite payload (email + role + optional department)
     */
    @Transactional
    public MemberDetailResponse inviteMember(UUID requesterId, UUID orgId, InviteMemberRequest request) {
        Membership requesterMembership = membershipService.validateRole(
                requesterId, orgId, Set.of(Role.OWNER, Role.ADMIN));

        // ADMIN cannot promote to OWNER
        if (requesterMembership.getRole() == Role.ADMIN && request.getRole() == Role.OWNER) {
            throw new BadRequestException("Admins cannot assign the OWNER role");
        }

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", orgId));

        User target = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No registered user found with email: " + request.getEmail()));

        if (membershipRepository.existsByIdUserIdAndIdOrganizationId(target.getId(), orgId)) {
            throw new BadRequestException("User '" + request.getEmail() + "' is already a member of this organization");
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = validateDepartmentBelongsToOrg(request.getDepartmentId(), orgId);
        }

        Membership membership = Membership.builder()
                .id(new MembershipId(target.getId(), orgId))
                .user(target)
                .organization(org)
                .role(request.getRole())
                .department(department)
                .build();

        membership = membershipRepository.save(membership);
        log.info("User {} invited to org {} as {} by {}", target.getEmail(), orgId, request.getRole(), requesterId);

        return toDetailResponse(membership);
    }

    // ─── UPDATE ROLE / DEPARTMENT ──────────────────────────────────────────────

    /**
     * Updates the role and/or department of an existing member.
     * Only OWNER or ADMIN can update. ADMIN cannot assign or remove OWNER role.
     */
    @Transactional
    public MemberDetailResponse updateMember(UUID requesterId, UUID orgId, UUID targetUserId,
                                             UpdateMemberRequest request) {
        Membership requesterMembership = membershipService.validateRole(
                requesterId, orgId, Set.of(Role.OWNER, Role.ADMIN));

        Membership target = membershipRepository
                .findByIdUserIdAndIdOrganizationId(targetUserId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User is not a member of this organization"));

        // Cannot modify yourself
        if (requesterId.equals(targetUserId)) {
            throw new BadRequestException("You cannot modify your own membership");
        }

        // ADMIN cannot touch OWNER members or assign OWNER role
        if (requesterMembership.getRole() == Role.ADMIN) {
            if (target.getRole() == Role.OWNER) {
                throw new BadRequestException("Admins cannot modify an OWNER member");
            }
            if (request.getRole() == Role.OWNER) {
                throw new BadRequestException("Admins cannot assign the OWNER role");
            }
        }

        // Prevent removing the last OWNER
        if (target.getRole() == Role.OWNER && request.getRole() != Role.OWNER) {
            long ownerCount = membershipRepository.countByIdOrganizationIdAndRole(orgId, Role.OWNER);
            if (ownerCount <= 1) {
                throw new BadRequestException("Cannot change role: the organization must have at least one OWNER");
            }
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = validateDepartmentBelongsToOrg(request.getDepartmentId(), orgId);
        }

        target.setRole(request.getRole());
        target.setDepartment(department);
        target = membershipRepository.save(target);

        log.info("Member {} in org {} updated to role {} by {}", targetUserId, orgId, request.getRole(), requesterId);
        return toDetailResponse(target);
    }

    // ─── REMOVE ───────────────────────────────────────────────────────────────

    /**
     * Removes a member from the organization.
     * Only OWNER or ADMIN can remove. Cannot remove the last OWNER.
     */
    @Transactional
    public void removeMember(UUID requesterId, UUID orgId, UUID targetUserId) {
        Membership requesterMembership = membershipService.validateRole(
                requesterId, orgId, Set.of(Role.OWNER, Role.ADMIN));

        Membership target = membershipRepository
                .findByIdUserIdAndIdOrganizationId(targetUserId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User is not a member of this organization"));

        if (requesterId.equals(targetUserId)) {
            throw new BadRequestException("You cannot remove yourself from the organization");
        }

        if (requesterMembership.getRole() == Role.ADMIN && target.getRole() == Role.OWNER) {
            throw new BadRequestException("Admins cannot remove an OWNER member");
        }

        if (target.getRole() == Role.OWNER) {
            long ownerCount = membershipRepository.countByIdOrganizationIdAndRole(orgId, Role.OWNER);
            if (ownerCount <= 1) {
                throw new BadRequestException("Cannot remove the last OWNER of the organization");
            }
        }

        membershipRepository.delete(target);
        log.info("Member {} removed from org {} by {}", targetUserId, orgId, requesterId);
    }

    // ─── GET SINGLE MEMBER ────────────────────────────────────────────────────

    /**
     * Returns the membership detail for a specific user in the org.
     * Requester must be a member (any role).
     */
    @Transactional(readOnly = true)
    public MemberDetailResponse getMember(UUID requesterId, UUID orgId, UUID targetUserId) {
        membershipService.validateMembership(requesterId, orgId);
        Membership target = membershipRepository
                .findByIdUserIdAndIdOrganizationId(targetUserId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User is not a member of this organization"));
        return toDetailResponse(target);
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────

    private Department validateDepartmentBelongsToOrg(UUID deptId, UUID orgId) {
        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", deptId));
        if (!dept.getOrganization().getId().equals(orgId)) {
            throw new BadRequestException("Department does not belong to this organization");
        }
        return dept;
    }

    private MemberDetailResponse toDetailResponse(Membership m) {
        return MemberDetailResponse.builder()
                .userId(m.getUser().getId())
                .userName(m.getUser().getName())
                .userEmail(m.getUser().getEmail())
                .userActive(m.getUser().isActive())
                .organizationId(m.getId().getOrganizationId())
                .role(m.getRole())
                .departmentId(m.getDepartment() != null ? m.getDepartment().getId() : null)
                .departmentName(m.getDepartment() != null ? m.getDepartment().getName() : null)
                .joinedAt(m.getCreatedAt())
                .build();
    }
}
