package com.smartdesk.ticket.dto;

import com.smartdesk.ticket.entity.TicketPriority;
import com.smartdesk.ticket.entity.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request payload for updating an existing ticket.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTicketRequest {

    private TicketStatus status;

    private TicketPriority priority;

    private UUID departmentId;
}
