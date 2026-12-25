CREATE TABLE itsm_incident (
    incident_id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    reporter_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(10000) NOT NULL,
    category VARCHAR(80) NOT NULL,
    impact VARCHAR(16) NOT NULL CHECK (impact IN ('HIGH', 'MEDIUM', 'LOW')),
    urgency VARCHAR(16) NOT NULL CHECK (urgency IN ('HIGH', 'MEDIUM', 'LOW')),
    priority VARCHAR(8) NOT NULL CHECK (priority IN ('P1', 'P2', 'P3', 'P4')),
    status VARCHAR(24) NOT NULL CHECK (status IN ('NEW', 'ACKNOWLEDGED', 'INVESTIGATING', 'RESTORED', 'RESOLVED', 'CLOSED')),
    assignee_id UUID,
    created_at TIMESTAMPTZ NOT NULL,
    acknowledged_at TIMESTAMPTZ,
    restored_at TIMESTAMPTZ,
    resolved_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    version BIGINT NOT NULL CHECK (version >= 0),
    PRIMARY KEY (tenant_id, incident_id),
    CHECK (acknowledged_at IS NULL OR acknowledged_at >= created_at),
    CHECK (restored_at IS NULL OR acknowledged_at IS NOT NULL AND restored_at >= acknowledged_at),
    CHECK (resolved_at IS NULL OR restored_at IS NOT NULL AND resolved_at >= restored_at),
    CHECK (closed_at IS NULL OR resolved_at IS NOT NULL AND closed_at >= resolved_at),
    CHECK (status NOT IN ('ACKNOWLEDGED', 'INVESTIGATING', 'RESTORED', 'RESOLVED', 'CLOSED') OR acknowledged_at IS NOT NULL),
    CHECK (status NOT IN ('RESTORED', 'RESOLVED', 'CLOSED') OR restored_at IS NOT NULL),
    CHECK (status NOT IN ('RESOLVED', 'CLOSED') OR resolved_at IS NOT NULL),
    CHECK (status <> 'CLOSED' OR closed_at IS NOT NULL),
    CHECK (
        (status = 'NEW' AND acknowledged_at IS NULL AND restored_at IS NULL AND resolved_at IS NULL AND closed_at IS NULL)
        OR (status IN ('ACKNOWLEDGED', 'INVESTIGATING') AND acknowledged_at IS NOT NULL AND restored_at IS NULL AND resolved_at IS NULL AND closed_at IS NULL)
        OR (status = 'RESTORED' AND acknowledged_at IS NOT NULL AND restored_at IS NOT NULL AND resolved_at IS NULL AND closed_at IS NULL)
        OR (status = 'RESOLVED' AND acknowledged_at IS NOT NULL AND restored_at IS NOT NULL AND resolved_at IS NOT NULL AND closed_at IS NULL)
        OR (status = 'CLOSED' AND acknowledged_at IS NOT NULL AND restored_at IS NOT NULL AND resolved_at IS NOT NULL AND closed_at IS NOT NULL)
    )
);

CREATE INDEX ix_itsm_incident_tenant_status_created
    ON itsm_incident (tenant_id, status, created_at DESC);

CREATE INDEX ix_itsm_incident_tenant_assignee
    ON itsm_incident (tenant_id, assignee_id, status)
    WHERE assignee_id IS NOT NULL;
