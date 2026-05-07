package com.smartdesk.ticket.controller;

import com.smartdesk.common.ApiResponse;
import com.smartdesk.security.CustomUserDetailsService;
import com.smartdesk.ticket.dto.CreateTicketRequest;
import com.smartdesk.ticket.dto.TicketResponse;
import com.smartdesk.ticket.dto.UpdateTicketRequest;
import com.smartdesk.ticket.service.TicketService;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Support ticket management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;
    private final CustomUserDetailsService customUserDetailsService;

    @PostMapping
    @Operation(summary = "Create a new ticket", description = "Creates a ticket within an organization")
    public ResponseEntity<ApiResponse<TicketResponse>> createTicket(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam UUID organizationId,
            @Valid @RequestBody CreateTicketRequest request) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        TicketResponse response = ticketService.createTicket(user.getId(), organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ticket created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get tickets by organization", description = "Lists tickets scoped by user role (Members see their own, Admins see all)")
    public ResponseEntity<ApiResponse<List<TicketResponse>>> getTicketsByOrganization(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam UUID organizationId) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        List<TicketResponse> responses = ticketService.getTicketsByOrganization(user.getId(), organizationId);
        return ResponseEntity.ok(ApiResponse.ok("Tickets retrieved successfully", responses));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific ticket", description = "Retrieves ticket details if the user has permission")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicketById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        TicketResponse response = ticketService.getTicketById(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Ticket retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update ticket", description = "Updates status, priority, or department (requires AGENT/ADMIN role)")
    public ResponseEntity<ApiResponse<TicketResponse>> updateTicket(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTicketRequest request) {

        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        TicketResponse response = ticketService.updateTicket(user.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.ok("Ticket updated successfully", response));
    }

    // --- AI Integration Stubs ---

    @PostMapping("/{id}/ai/classify")
    @Operation(summary = "AI Classification (Stub)", description = "Future endpoint for AI to suggest priority and department")
    public ResponseEntity<ApiResponse<String>> aiClassifyTicket(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        
        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        // Ensure user has access before allowing AI classification
        ticketService.getTicketById(user.getId(), id);
        
        return ResponseEntity.ok(ApiResponse.ok("AI Classification pending implementation", "Success"));
    }

    @PostMapping("/{id}/ai/suggest-response")
    @Operation(summary = "AI Response Suggestion (Stub)", description = "Future endpoint for AI to generate a suggested reply")
    public ResponseEntity<ApiResponse<String>> aiSuggestResponse(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        
        User user = customUserDetailsService.loadUserEntityByEmail(userDetails.getUsername());
        // Ensure user has access
        ticketService.getTicketById(user.getId(), id);
        
        return ResponseEntity.ok(ApiResponse.ok("AI Response Suggestion pending implementation", "Success"));
    }
}
