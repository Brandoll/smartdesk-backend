package com.smartdesk.user.controller;

import com.smartdesk.common.ApiResponse;
import com.smartdesk.security.CustomUserDetailsService;
import com.smartdesk.user.dto.UpdateUserRequest;
import com.smartdesk.user.dto.UserResponse;
import com.smartdesk.user.entity.User;
import com.smartdesk.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user profile management endpoints.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final CustomUserDetailsService customUserDetailsService;

    @Operation(summary = "Get current user profile",
            description = "Returns the profile of the currently authenticated user")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        UserResponse response = userService.getProfile(user.getId());

        return ResponseEntity.ok(ApiResponse.ok("User profile retrieved successfully", response));
    }

    @Operation(summary = "Update current user profile",
            description = "Updates the profile of the currently authenticated user")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateUserRequest request) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        UserResponse response = userService.updateProfile(user.getId(), request);

        return ResponseEntity.ok(ApiResponse.ok("User profile updated successfully", response));
    }

}
