package com.smartdesk.membership.controller;

import com.smartdesk.common.ApiResponse;
import com.smartdesk.membership.dto.InviteMemberRequest;
import com.smartdesk.membership.dto.MemberDetailResponse;
import com.smartdesk.membership.dto.UpdateMemberRequest;
import com.smartdesk.membership.service.AdminMembershipService;
import com.smartdesk.security.CustomUserDetailsService;
import com.smartdesk.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for organization member management.
 * Exposes CRUD operations scoped to /api/organizations/{orgId}/members.
 * Role enforcement: OWNER and ADMIN can invite/update/remove; any member can list/view.
 */
@RestController
@RequestMapping("/api/organizations/{orgId}/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Organization member management (Admin Panel)")
@SecurityRequirement(name = "bearerAuth")
public class MembershipController {

    private final AdminMembershipService adminMembershipService;
    private final CustomUserDetailsService customUserDetailsService;

    // ─── LIST ALL MEMBERS ─────────────────────────────────────────────────────

    @Operation(summary = "List all members",
            description = "Returns all members of the organization with their role and department. Any member can view.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<MemberDetailResponse>>> listMembers(
            @Parameter(description = "Organization ID") @PathVariable UUID orgId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        List<MemberDetailResponse> members = adminMembershipService.listMembers(me.getId(), orgId);
        return ResponseEntity.ok(ApiResponse.ok("Members retrieved successfully", members));
    }

    // ─── LIST BY DEPARTMENT ───────────────────────────────────────────────────

    @Operation(summary = "List members by department",
            description = "Returns members assigned to a specific department within the organization.")
    @GetMapping("/by-department/{deptId}")
    public ResponseEntity<ApiResponse<List<MemberDetailResponse>>> listByDepartment(
            @PathVariable UUID orgId,
            @PathVariable UUID deptId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        List<MemberDetailResponse> members = adminMembershipService.listMembersByDepartment(me.getId(), orgId, deptId);
        return ResponseEntity.ok(ApiResponse.ok("Members retrieved successfully", members));
    }

    // ─── GET SINGLE MEMBER ────────────────────────────────────────────────────

    @Operation(summary = "Get member details",
            description = "Returns the role and department of a specific member in the organization.")
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<MemberDetailResponse>> getMember(
            @PathVariable UUID orgId,
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        MemberDetailResponse member = adminMembershipService.getMember(me.getId(), orgId, userId);
        return ResponseEntity.ok(ApiResponse.ok("Member retrieved successfully", member));
    }

    // ─── INVITE MEMBER ────────────────────────────────────────────────────────

    @Operation(summary = "Invite a member",
            description = "Invites an existing registered user to the organization with a given role. " +
                          "Requires OWNER or ADMIN role. ADMINs cannot assign the OWNER role.")
    @PostMapping
    public ResponseEntity<ApiResponse<MemberDetailResponse>> inviteMember(
            @PathVariable UUID orgId,
            @Valid @RequestBody InviteMemberRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        MemberDetailResponse member = adminMembershipService.inviteMember(me.getId(), orgId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Member invited successfully", member));
    }

    // ─── UPDATE MEMBER ROLE / DEPARTMENT ─────────────────────────────────────

    @Operation(summary = "Update member role or department",
            description = "Changes the role and/or department of an existing member. " +
                          "Requires OWNER or ADMIN role. ADMINs cannot modify OWNERs.")
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<MemberDetailResponse>> updateMember(
            @PathVariable UUID orgId,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateMemberRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        MemberDetailResponse member = adminMembershipService.updateMember(me.getId(), orgId, userId, request);
        return ResponseEntity.ok(ApiResponse.ok("Member updated successfully", member));
    }

    // ─── REMOVE MEMBER ────────────────────────────────────────────────────────

    @Operation(summary = "Remove a member",
            description = "Removes a user from the organization. " +
                          "Requires OWNER or ADMIN role. Cannot remove the last OWNER.")
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable UUID orgId,
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User me = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        adminMembershipService.removeMember(me.getId(), orgId, userId);
        return ResponseEntity.ok(ApiResponse.ok("Member removed successfully", null));
    }
}
