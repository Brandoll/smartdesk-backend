package com.smartdesk.membership.entity;

/**
 * Enum representing the roles a user can have within an organization.
 * <ul>
 *   <li>OWNER - Full administrative access, creator of the organization</li>
 *   <li>ADMIN - Administrative access, can manage departments and members</li>
 *   <li>AGENT - Can handle and resolve tickets</li>
 *   <li>MEMBER - Can create tickets</li>
 * </ul>
 */
public enum Role {
    OWNER,
    ADMIN,
    AGENT,
    MEMBER
}
