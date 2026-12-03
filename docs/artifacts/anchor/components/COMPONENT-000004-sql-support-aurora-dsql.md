# COMPONENT-000004: Aurora DSQL Support (`sql_support_aurora_dsql`) #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

`sql_support_aurora_dsql` (`org.makechtec.software:sql_support_aurora_dsql:1.0.2-RELEASE`) adapts `ConnectionPool` and `WithPoolEngine<T>` for **AWS Aurora DSQL** clusters using `software.amazon.dsql.jdbc.DSQLConnector` and enforced direct TLS verification.

### Class Inventory (`org.makechtec.software.sql_support`) ###

| Class / Record | Implements | Responsibility |
| :--- | :--- | :--- |
| `AuroraPostgresPooledConnectionCreator` | `PooledConnectionCreator` | Accepts `(endpoint, user)`, loads `software.amazon.dsql.jdbc.DSQLConnector`, and opens `jdbc:aws-dsql:postgresql://<endpoint>/postgres?user=<user>` with SSL properties |
| `AuroraPostgresPooledConnection` | `PooledConnection` | Wraps `java.sql.Connection`; checks liveness with `SELECT 1;` in `isUsable()` and delegates `close()` |

### Enforced SSL Connection Properties ###

| Property | Value | Purpose |
| :--- | :--- | :--- |
| `sslmode` | `verify-full` | Enforces full server certificate and hostname verification |
| `sslfactory` | `org.postgresql.ssl.DefaultJavaSSLFactory` | Uses the default JVM SSL socket factory |
| `sslNegotiation` | `direct` | Enables direct TLS negotiation for Aurora DSQL |

### Component Integration ###

```mermaid
flowchart LR
    App[Consumer Application] --> Pool[ConnectionPool]
    Pool --> Creator[AuroraPostgresPooledConnectionCreator]
    Creator --> Conn[AuroraPostgresPooledConnection]
    Conn --> DSQL[(AWS Aurora DSQL via DSQLConnector)]
```

### Related ADRs ###

* [ADR-000002](../adrs/ADR-000002-multi-project-modular-architecture.md)
* [ADR-000004](../adrs/ADR-000004-custom-blocking-deque-connection-pool.md)
* [ADR-000005](../adrs/ADR-000005-aurora-dsql-ssl-connection-strategy.md)
