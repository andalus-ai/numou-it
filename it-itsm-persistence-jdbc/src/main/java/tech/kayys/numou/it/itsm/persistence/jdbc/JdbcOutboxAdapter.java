package tech.kayys.numou.it.itsm.persistence.jdbc;

import tech.kayys.numou.it.itsm.application.ApplicationPorts.DomainEvent;
import tech.kayys.numou.it.itsm.application.ApplicationPorts.Events;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Appends provider-neutral event envelopes in the active aggregate transaction. */
public final class JdbcOutboxAdapter implements Events {
    private static final String INSERT = """
            INSERT INTO itsm_outbox_event
              (event_id, tenant_id, event_type, aggregate_id, aggregate_version, correlation_id, occurred_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private final JdbcTransactionContext transactions;
    private final Clock clock;

    public JdbcOutboxAdapter(JdbcTransactionContext transactions, Clock clock) {
        this.transactions = Objects.requireNonNull(transactions);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void append(List<DomainEvent> events) {
        Objects.requireNonNull(events);
        if (events.isEmpty()) return;
        try (PreparedStatement statement = transactions.requireConnection().prepareStatement(INSERT)) {
            for (DomainEvent event : events) {
                Objects.requireNonNull(event);
                statement.setObject(1, UUID.randomUUID());
                statement.setObject(2, event.tenantId());
                statement.setString(3, event.eventType());
                statement.setString(4, event.aggregateId());
                statement.setLong(5, event.version());
                statement.setString(6, event.correlationId());
                statement.setTimestamp(7, Timestamp.from(clock.instant()));
                statement.addBatch();
            }
            statement.executeBatch();
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to append ITSM outbox events", e);
        }
    }
}
