-- V3: Create asset assignments table for employee–asset relationship
CREATE TABLE asset_assignments (
    id            BIGSERIAL       PRIMARY KEY,
    employee_id   BIGINT          NOT NULL REFERENCES employees(id),
    asset_id      VARCHAR(255)    NOT NULL,
    assigned_at   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    returned_at   TIMESTAMPTZ,
    status        VARCHAR(20)     NOT NULL DEFAULT 'ASSIGNED',
    created_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ
);

CREATE INDEX idx_asset_assignments_employee ON asset_assignments (employee_id);
CREATE INDEX idx_asset_assignments_asset ON asset_assignments (asset_id);
CREATE INDEX idx_asset_assignments_status ON asset_assignments (status);
