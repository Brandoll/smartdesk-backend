package com.smartdesk.ticket.dto;

import com.smartdesk.ticket.entity.TicketPriority;
import com.smartdesk.ticket.entity.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response payload representing a support ticket.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    
    private UUID id;
    private String title;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;
    
    private UUID requesterId;
    private String requesterName;
    
    private UUID departmentId;
    private String departmentName;
    
    private UUID organizationId;
    
    private Instant createdAt;
    private Instant updatedAt;
}
