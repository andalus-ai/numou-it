package tech.kayys.numou.it.itsm.persistence.jdbc;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.postgresql.ds.PGSimpleDataSource;
import tech.kayys.numou.it.itsm.application.ApplicationPorts.AuditRecord;
import tech.kayys.numou.it.itsm.application.ApplicationPorts.DomainEvent;
import tech.kayys.numou.it.itsm.incident.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class JdbcIncidentRepositoryPostgresTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    private PGSimpleDataSource dataSource;
    private JdbcTransactionContext transactions;
    private JdbcUnitOfWork unitOfWork;
    private JdbcIncidentRepository incidents;
    private JdbcAuditAdapter audit;
    private JdbcOutboxAdapter outbox;

    @BeforeEach
    void setUp() {
        Flyway.configure().dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration").load().migrate();
        dataSource = new PGSimpleDataSource();
        dataSource.setURL(POSTGRES.getJdbcUrl());
        dataSource.setUser(POSTGRES.getUsername());
        dataSource.setPassword(POSTGRES.getPassword());
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("TRUNCATE TABLE itsm_incident, itsm_audit_record, itsm_outbox_event");
        } catch (Exception e) {
            throw new IllegalStateException("Unable to reset PostgreSQL integration-test schema", e);
        }
        transactions = new JdbcTransactionContext();
        unitOfWork = new JdbcUnitOfWork(dataSource, transactions);
        incidents = new JdbcIncidentRepository(transactions);
        audit = new JdbcAuditAdapter(transactions, Clock.systemUTC());
        outbox = new JdbcOutboxAdapter(transactions, Clock.systemUTC());
    }

    @Test
    void migrationsCreateIncidentAuditAndOutboxTables() throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT count(*) FROM information_schema.tables WHERE table_schema=current_schema() AND table_name IN ('itsm_incident','itsm_audit_record','itsm_outbox_event')")) {
            assertTrue(r.next());
            assertEquals(3, r.getInt(1));
        }
    }

    @Test
    void repositoryNeverReturnsAnotherTenantsIncident() {
        UUID tenantA = UUID.randomUUID();
        Incident incident = newIncident(tenantA);
        unitOfWork.execute(() -> { incidents.save(incident, -1); return null; });
        assertTrue(unitOfWork.execute(() -> incidents.find(tenantA, incident.id()).isPresent()));
        assertTrue(unitOfWork.execute(() -> incidents.find(UUID.randomUUID(), incident.id()).isEmpty()));
    }

    @Test
    void staleVersionIsRejectedAfterSuccessfulUpdate() {
        UUID tenant = UUID.randomUUID();
        Incident incident = newIncident(tenant);
        unitOfWork.execute(() -> { incidents.save(incident, -1); return null; });
        incident.assign(UUID.randomUUID(), UUID.randomUUID());
        unitOfWork.execute(() -> { incidents.save(incident, 0); return null; });
        assertThrows(JdbcOptimisticLockException.class,
                () -> unitOfWork.execute(() -> { incidents.save(incident, 0); return null; }));
        assertEquals(1, unitOfWork.execute(() -> incidents.find(tenant, incident.id()).orElseThrow().version()));
    }

    @Test
    void incidentAuditAndOutboxRollbackAsOneUnitOfWork() throws Exception {
        UUID tenant = UUID.randomUUID();
        UUID actor = UUID.randomUUID();
        Incident incident = newIncident(tenant);
        assertThrows(IllegalStateException.class, () -> unitOfWork.execute(() -> {
            incidents.save(incident, -1);
            audit.record(new AuditRecord(tenant, actor, "INCIDENT_REGISTERED", incident.id().value().toString(), 0, "corr-1"));
            outbox.append(List.of(new DomainEvent(tenant, "IncidentRegistered", incident.id().value().toString(), 0, "corr-1")));
            throw new IllegalStateException("force rollback");
        }));
        assertEquals(0, count("itsm_incident"));
        assertEquals(0, count("itsm_audit_record"));
        assertEquals(0, count("itsm_outbox_event"));
    }

    private Incident newIncident(UUID tenant) {
        return Incident.register(IncidentId.of(UUID.randomUUID()), tenant, UUID.randomUUID(),
                "Database unavailable", "Production database cannot be reached", "availability",
                IncidentImpact.HIGH, IncidentUrgency.HIGH, IncidentPriorityPolicy.standard(),
                Instant.parse("2026-12-29T10:00:00Z"));
    }

    private int count(String table) throws Exception {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT count(*) FROM " + table)) {
            assertTrue(r.next());
            return r.getInt(1);
        }
    }
}