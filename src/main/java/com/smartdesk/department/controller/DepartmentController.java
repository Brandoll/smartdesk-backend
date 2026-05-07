package com.smartdesk.department.controller;

import com.smartdesk.common.ApiResponse;
import com.smartdesk.department.dto.CreateDepartmentRequest;
import com.smartdesk.department.dto.DepartmentResponse;
import com.smartdesk.department.service.DepartmentService;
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
 * REST controller for department management endpoints.
 */
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Tag(name = "Departments", description = "Department (resolver area) management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final CustomUserDetailsService customUserDetailsService;

    @Operation(summary = "Create department",
            description = "Creates a new department in an organization. Requires OWNER or ADMIN role.")
    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponse>> create(
            @Valid @RequestBody CreateDepartmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        DepartmentResponse response = departmentService.create(request, user.getId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Department created successfully", response));
    }

    @Operation(summary = "List departments by organization",
            description = "Returns all active departments for an organization. Requires membership.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getByOrganization(
            @Parameter(description = "Organization ID", required = true)
            @RequestParam UUID organizationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        List<DepartmentResponse> response = departmentService.getByOrganization(organizationId, user.getId());

        return ResponseEntity.ok(ApiResponse.ok("Departments retrieved successfully", response));
    }

}
