-- =============================================
-- SmartDesk - V6: Add department_id to memberships
-- Allows assigning a member to a specific department within the org
-- =============================================
ALTER TABLE memberships
    ADD COLUMN department_id UUID NULL,
    ADD CONSTRAINT fk_memberships_department
        FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL;

CREATE INDEX idx_memberships_department ON memberships(department_id);
