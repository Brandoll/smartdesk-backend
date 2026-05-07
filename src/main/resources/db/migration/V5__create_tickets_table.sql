-- =============================================
-- SmartDesk - V5: Tickets table
-- =============================================
CREATE TABLE tickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    requester_id UUID NOT NULL,
    department_id UUID,
    organization_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_tickets_requester
        FOREIGN KEY (requester_id) REFERENCES users(id),

    CONSTRAINT fk_tickets_department
        FOREIGN KEY (department_id) REFERENCES departments(id),

    CONSTRAINT fk_tickets_organization
        FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE,

    CONSTRAINT chk_ticket_status
        CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),

    CONSTRAINT chk_ticket_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
);

CREATE INDEX idx_tickets_org ON tickets(organization_id);
CREATE INDEX idx_tickets_requester ON tickets(requester_id);
CREATE INDEX idx_tickets_status ON tickets(organization_id, status);
CREATE INDEX idx_tickets_priority ON tickets(organization_id, priority);
CREATE INDEX idx_tickets_department ON tickets(department_id);
