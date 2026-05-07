package com.smartdesk.membership.dto;

import com.smartdesk.membership.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for updating a member's role or department within an organization.
 * Only OWNER and ADMIN can update memberships.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMemberRequest {

    @NotNull(message = "Role is required")
    private Role role;

    /** Optional: re-assign the member to a different department (null = no department) */
    private UUID departmentId;

}
