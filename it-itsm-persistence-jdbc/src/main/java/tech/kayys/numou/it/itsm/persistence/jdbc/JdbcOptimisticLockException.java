package tech.kayys.numou.it.itsm.persistence.jdbc;

/** Raised when a tenant-scoped aggregate write does not match its expected version. */
public final class JdbcOptimisticLockException extends RuntimeException {
    public JdbcOptimisticLockException(String aggregate, String id, long expectedVersion) {
        super("Concurrent update detected for " + aggregate + " " + id + " at expected version " + expectedVersion);
    }
}
