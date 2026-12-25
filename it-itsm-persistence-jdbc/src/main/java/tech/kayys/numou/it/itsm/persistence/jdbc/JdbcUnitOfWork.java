package tech.kayys.numou.it.itsm.persistence.jdbc;

import tech.kayys.numou.it.itsm.application.ApplicationPorts.UnitOfWork;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.function.Supplier;

/** JDBC unit of work. Nested calls join the current transaction and propagate rollback-only. */
public final class JdbcUnitOfWork implements UnitOfWork {
    private final DataSource dataSource;
    private final JdbcTransactionContext transactionContext;
    private final ThreadLocal<TransactionState> state = new ThreadLocal<>();

    public JdbcUnitOfWork(DataSource dataSource, JdbcTransactionContext transactionContext) {
        this.dataSource = Objects.requireNonNull(dataSource);
        this.transactionContext = Objects.requireNonNull(transactionContext);
    }

    @Override
    public <T> T execute(Supplier<T> work) {
        Objects.requireNonNull(work);
        TransactionState existing = state.get();
        if (existing != null) {
            try { return work.get(); }
            catch (RuntimeException | Error failure) {
                existing.rollbackOnly = true;
                throw failure;
            }
        }

        try (Connection connection = dataSource.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            TransactionState transaction = new TransactionState();
            state.set(transaction);
            boolean bound = false;
            try {
                transactionContext.bind(connection);
                bound = true;
                T result = work.get();
                if (transaction.rollbackOnly) {
                    throw new IllegalStateException("ITSM transaction was marked rollback-only");
                }
                connection.commit();
                return result;
            } catch (SQLException failure) {
                rollback(connection, failure);
                throw new JdbcPersistenceException("ITSM JDBC transaction failed", failure);
            } catch (RuntimeException | Error failure) {
                rollback(connection, failure);
                throw failure;
            } finally {
                if (bound) transactionContext.unbind();
                state.remove();
                try { connection.setAutoCommit(previousAutoCommit); }
                catch (SQLException ignored) { /* Closing the connection is the final cleanup boundary. */ }
            }
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to open ITSM JDBC transaction", e);
        }
    }

    private static void rollback(Connection connection, Throwable failure) {
        try { connection.rollback(); }
        catch (SQLException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
    }

    private static final class TransactionState { private boolean rollbackOnly; }
}
