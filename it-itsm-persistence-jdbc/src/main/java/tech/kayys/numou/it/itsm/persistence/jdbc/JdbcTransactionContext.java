package tech.kayys.numou.it.itsm.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/** Shares one caller-owned connection across repositories and side-effect adapters. */
public final class JdbcTransactionContext {
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    void bind(Connection connection) {
        if (current.get() != null) throw new IllegalStateException("A JDBC transaction is already bound");
        current.set(Objects.requireNonNull(connection));
    }

    void unbind() { current.remove(); }

    public Connection requireConnection() {
        Connection connection = current.get();
        if (connection == null) throw new IllegalStateException("No active ITSM JDBC transaction");
        try {
            if (connection.isClosed()) throw new IllegalStateException("The active JDBC connection is closed");
        } catch (SQLException e) {
            throw new JdbcPersistenceException("Unable to inspect active JDBC connection", e);
        }
        return connection;
    }
}
