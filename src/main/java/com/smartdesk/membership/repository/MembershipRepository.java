package com.smartdesk.membership.repository;

import com.smartdesk.membership.entity.Membership;
import com.smartdesk.membership.entity.MembershipId;
import com.smartdesk.membership.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Membership entity operations.
 * Provides queries for tenant-scoped access control and member management.
 */
@Repository
public interface MembershipRepository extends JpaRepository<Membership, MembershipId> {

    List<Membership> findByIdUserId(UUID userId);

    List<Membership> findByIdOrganizationId(UUID organizationId);

    Optional<Membership> findByIdUserIdAndIdOrganizationId(UUID userId, UUID organizationId);

    boolean existsByIdUserIdAndIdOrganizationId(UUID userId, UUID organizationId);

    /** All members of an org with their user + department data eagerly loaded */
    @Query("SELECT m FROM Membership m " +
           "JOIN FETCH m.user " +
           "LEFT JOIN FETCH m.department " +
           "WHERE m.id.organizationId = :orgId " +
           "ORDER BY m.role ASC, m.user.name ASC")
    List<Membership> findAllByOrgIdWithDetails(@Param("orgId") UUID orgId);

    /** Count members by role in an org (e.g. how many OWNERs remain) */
    long countByIdOrganizationIdAndRole(UUID organizationId, Role role);

    /** Find members of a specific department */
    @Query("SELECT m FROM Membership m JOIN FETCH m.user " +
           "WHERE m.id.organizationId = :orgId AND m.department.id = :deptId")
    List<Membership> findByOrgAndDepartment(@Param("orgId") UUID orgId,
                                            @Param("deptId") UUID deptId);
}
