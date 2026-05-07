package com.smartdesk.organization.controller;

import com.smartdesk.common.ApiResponse;
import com.smartdesk.organization.dto.CreateOrganizationRequest;
import com.smartdesk.organization.dto.OrganizationResponse;
import com.smartdesk.organization.service.OrganizationService;
import com.smartdesk.security.CustomUserDetailsService;
import com.smartdesk.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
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

/**
 * REST controller for organization management endpoints.
 */
@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class OrganizationController {

    private final OrganizationService organizationService;
    private final CustomUserDetailsService customUserDetailsService;

    @Operation(summary = "Create organization",
            description = "Creates a new organization. The authenticated user becomes the OWNER.")
    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationResponse>> create(
            @Valid @RequestBody CreateOrganizationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        OrganizationResponse response = organizationService.create(request, user.getId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Organization created successfully", response));
    }

    @Operation(summary = "List user organizations",
            description = "Returns all organizations the authenticated user belongs to")
    @GetMapping
    public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getMyOrganizations(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        List<OrganizationResponse> response = organizationService.getByUser(user.getId());

        return ResponseEntity.ok(ApiResponse.ok("Organizations retrieved successfully", response));
    }

}
