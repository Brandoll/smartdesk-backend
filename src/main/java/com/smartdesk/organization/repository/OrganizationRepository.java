package com.smartdesk.organization.repository;

import com.smartdesk.organization.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Organization entity operations.
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    /**
     * Finds all organizations a user belongs to via their memberships.
     *
     * @param userId the user's UUID
     * @return list of organizations
     */
    @Query("SELECT o FROM Organization o " +
           "JOIN Membership m ON m.organization.id = o.id " +
           "WHERE m.user.id = :userId AND o.active = true")
    List<Organization> findAllByUserId(@Param("userId") UUID userId);

}
