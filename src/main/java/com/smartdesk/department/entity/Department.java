package com.smartdesk.department.entity;

import com.smartdesk.common.BaseEntity;
import com.smartdesk.organization.entity.Organization;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * Represents a department (resolver area) within an organization.
 * Tickets can be assigned to departments for resolution.
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

}
