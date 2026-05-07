package com.smartdesk.membership.dto;

import com.smartdesk.membership.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Enriched response DTO for a member within an organization.
 * Includes user info + role + optional department assignment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDetailResponse {

    private UUID userId;
    private String userName;
    private String userEmail;
    private boolean userActive;

    private UUID organizationId;
    private Role role;

    // Department assignment (nullable)
    private UUID departmentId;
    private String departmentName;

    private Instant joinedAt;

}
