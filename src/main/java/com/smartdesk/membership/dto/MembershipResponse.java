package com.smartdesk.membership.dto;

import com.smartdesk.membership.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for membership information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipResponse {

    private UUID userId;
    private UUID organizationId;
    private String userName;
    private String organizationName;
    private Role role;
    private Instant createdAt;

}
