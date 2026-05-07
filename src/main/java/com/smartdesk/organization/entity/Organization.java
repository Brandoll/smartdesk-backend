package com.smartdesk.organization.entity;

import com.smartdesk.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Represents an organization (tenant) in the SmartDesk platform.
 * All tickets, departments, and memberships are scoped to an organization.
 */
@Entity
@Table(name = "organizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "sector", length = 100)
    private String sector;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

}
