package tech.kayys.numou.it.itsm.persistence.jdbc;

import tech.kayys.numou.it.itsm.application.ApplicationPorts.Audit;
import tech.kayys.numou.it.itsm.application.ApplicationPorts.AuditRecord;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.Objects;

/** Appends audit records using the active aggregate transaction. */
public final class JdbcAuditAdapter implements Audit {
    private static final String INSERT = """
            INSERT INTO itsm_audit_record
              (tenant_id, actor_id, action, aggregate_id, aggregate_version, correlation_id, occurred_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private final JdbcTransactionContext transactions;
    private final Clock clock;

    public JdbcAuditAdapter(JdbcTransactionContext transactions, Clock clock) {
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void record(AuditRecord record) {
        Objects.requireNonNull(record);
        try (PreparedStatement statement = transactions.requireConnection().prepareStatement(INSERT)) {
            statement.setObject(1, record.tenantId());
            statement.setObject(2, record.actorId());
            statement.setString(3, record.action());
            statement.setString(4, record.aggregateId());
            statement.setLong(5, record.version());
            statement.setString(6, record.correlationId());
            statement.setTimestamp(7, Timestamp.from(clock.instant()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to append ITSM audit record", e);
        }
    }
}
