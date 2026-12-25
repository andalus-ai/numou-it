package tech.kayys.numou.it.itsm.persistence.jdbc;

import tech.kayys.numou.it.itsm.incident.Incident;
import tech.kayys.numou.it.itsm.incident.IncidentId;
import tech.kayys.numou.it.itsm.incident.IncidentImpact;
import tech.kayys.numou.it.itsm.incident.IncidentPriority;
import tech.kayys.numou.it.itsm.incident.IncidentStatus;
import tech.kayys.numou.it.itsm.incident.IncidentUrgency;
import tech.kayys.numou.it.itsm.incident.application.IncidentApplicationPorts.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** PostgreSQL incident repository. Every lookup and mutation is tenant-qualified. */
public final class JdbcIncidentRepository implements Repository {
    private static final String FIND = """
            SELECT incident_id, tenant_id, reporter_id, title, description, category,
                   impact, urgency, priority, status, assignee_id, created_at,
                   acknowledged_at, restored_at, resolved_at, closed_at, version
              FROM itsm_incident
             WHERE tenant_id = ? AND incident_id = ?
            """;

    private static final String INSERT = """
            INSERT INTO itsm_incident
              (incident_id, tenant_id, reporter_id, title, description, category,
               impact, urgency, priority, status, assignee_id, created_at,
               acknowledged_at, restored_at, resolved_at, closed_at, version)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE = """
            UPDATE itsm_incident
               SET reporter_id = ?, title = ?, description = ?, category = ?,
                   impact = ?, urgency = ?, priority = ?, status = ?, assignee_id = ?,
                   created_at = ?, acknowledged_at = ?, restored_at = ?, resolved_at = ?,
                   closed_at = ?, version = ?
             WHERE tenant_id = ? AND incident_id = ? AND version = ?
            """;

    private final JdbcTransactionContext transactions;

    public JdbcIncidentRepository(JdbcTransactionContext transactions) {
        this.transactions = Objects.requireNonNull(transactions);
    }

    @Override
    public Optional<Incident> find(UUID tenantId, IncidentId incidentId) {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(incidentId, "incidentId");
        try (PreparedStatement statement = transactions.requireConnection().prepareStatement(FIND)) {
            statement.setObject(1, tenantId);
            statement.setObject(2, incidentId.value());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(map(result));
            }
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to load tenant-scoped ITSM incident", e);
        }
    }

    @Override
    public void save(Incident incident, long expectedVersion) {
        Objects.requireNonNull(incident, "incident");
        if (expectedVersion < -1) throw new IllegalArgumentException("expectedVersion must be -1 for insert or non-negative for update");
        if (expectedVersion == -1 && incident.version() != 0)
            throw new IllegalArgumentException("A new incident must start at version 0");
        if (expectedVersion >= 0 && incident.version() != expectedVersion + 1)
            throw new IllegalArgumentException("An updated incident must advance exactly one version");
        try {
            if (expectedVersion == -1) insert(incident);
            else update(incident, expectedVersion);
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to persist ITSM incident", e);
        }
    }

    private void insert(Incident incident) throws SQLException {
        try (PreparedStatement statement = transactions.requireConnection().prepareStatement(INSERT)) {
            int i = 1;
            statement.setObject(i++, incident.id().value());
            statement.setObject(i++, incident.tenantId());
            statement.setObject(i++, incident.reporterId());
            statement.setString(i++, incident.title());
            statement.setString(i++, incident.description());
            statement.setString(i++, incident.category());
            statement.setString(i++, incident.impact().name());
            statement.setString(i++, incident.urgency().name());
            statement.setString(i++, incident.priority().name());
            statement.setString(i++, incident.status().name());
            statement.setObject(i++, incident.assigneeId());
            statement.setTimestamp(i++, timestamp(incident.createdAt()));
            statement.setTimestamp(i++, timestamp(incident.acknowledgedAt()));
            statement.setTimestamp(i++, timestamp(incident.restoredAt()));
            statement.setTimestamp(i++, timestamp(incident.resolvedAt()));
            statement.setTimestamp(i++, timestamp(incident.closedAt()));
            statement.setLong(i, incident.version());
            if (statement.executeUpdate() != 1) throw new SQLException("Incident insert did not affect exactly one row");
        }
    }

    private void update(Incident incident, long expectedVersion) throws SQLException {
        try (PreparedStatement statement = transactions.requireConnection().prepareStatement(UPDATE)) {
            int i = 1;
            statement.setObject(i++, incident.reporterId());
            statement.setString(i++, incident.title());
            statement.setString(i++, incident.description());
            statement.setString(i++, incident.category());
            statement.setString(i++, incident.impact().name());
            statement.setString(i++, incident.urgency().name());
            statement.setString(i++, incident.priority().name());
            statement.setString(i++, incident.status().name());
            statement.setObject(i++, incident.assigneeId());
            statement.setTimestamp(i++, timestamp(incident.createdAt()));
            statement.setTimestamp(i++, timestamp(incident.acknowledgedAt()));
            statement.setTimestamp(i++, timestamp(incident.restoredAt()));
            statement.setTimestamp(i++, timestamp(incident.resolvedAt()));
            statement.setTimestamp(i++, timestamp(incident.closedAt()));
            statement.setLong(i++, incident.version());
            statement.setObject(i++, incident.tenantId());
            statement.setObject(i++, incident.id().value());
            statement.setLong(i, expectedVersion);
            if (statement.executeUpdate() != 1) {
                throw new JdbcOptimisticLockException("Incident", incident.id().value().toString(), expectedVersion);
            }
        }
    }

    private static Incident map(ResultSet result) throws SQLException {
        return Incident.reconstitute(
                IncidentId.of(result.getObject("incident_id", UUID.class)),
                result.getObject("tenant_id", UUID.class),
                result.getObject("reporter_id", UUID.class),
                result.getString("title"),
                result.getString("description"),
                result.getString("category"),
                IncidentImpact.valueOf(result.getString("impact")),
                IncidentUrgency.valueOf(result.getString("urgency")),
                IncidentPriority.valueOf(result.getString("priority")),
                IncidentStatus.valueOf(result.getString("status")),
                result.getObject("assignee_id", UUID.class),
                instant(result, "created_at"),
                instant(result, "acknowledged_at"),
                instant(result, "restored_at"),
                instant(result, "resolved_at"),
                instant(result, "closed_at"),
                result.getLong("version"));
    }

    private static Timestamp timestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    private static Instant instant(ResultSet result, String column) throws SQLException {
        Timestamp value = result.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
