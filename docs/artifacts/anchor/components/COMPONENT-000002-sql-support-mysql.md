# COMPONENT-000002: MySQL Support (`sql_support_mysql`) #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

`sql_support_mysql` (`org.makechtec.software:sql_support_mysql:1.0.0-RELEASE`) provides MySQL-specific JDBC implementations of the `sql_support_specifications` contracts using `com.mysql:mysql-connector-j:9.3.0`. It supports both pooled connections (via `ConnectionPool` and `WithPoolEngine<T>`) and standalone per-call connections (via `MysqlEngine<T>`).

### Class Inventory (`org.makechtec.software.sql_support`) ###

| Class / Record | Implements | Responsibility |
| :--- | :--- | :--- |
| `MySQLPooledConnection` | `PooledConnection` | Wraps `java.sql.Connection`; validates liveness with `SELECT 1;` in `isUsable()` and delegates `close()` |
| `MySQLPooledConnectionCreator` | `PooledConnectionCreator` | Loads `com.mysql.cj.jdbc.Driver` and opens `jdbc:mysql://<hostname>:<port>/<database>` connections from `ConnectionInformation` |
| `MysqlEngine<T>` | `SQLEngineBuilder<T>` | Non-pooled fluent engine delegating `run`, `update`, and `updateWithGeneratedKey` to `CallExecutor<T>` |

### Component Integration ###

```mermaid
flowchart LR
    App[Consumer Application] --> Pool[ConnectionPool]
    App --> MysqlEng[MysqlEngine]
    Pool --> Creator[MySQLPooledConnectionCreator]
    Creator --> Pooled[MySQLPooledConnection]
    Pooled --> Driver[(MySQL Connector/J 9.3.0)]
    MysqlEng --> CallExec[CallExecutor / SQLSupport]
    CallExec --> Driver
```

### Verification & Tests ###

* `ConnectionMysqlTest`: Verifies `MysqlEngine<Void>` query execution when `isRealConnection=true`.
* `WithPoolEngineTest`: Tests `WithPoolEngine<Dto>` with mocked `Connection` (`run()`) and live MySQL pool boot, SQL error recovery, connection regeneration, and pooled vs. non-pooled timing when `isRealConnection=true`.

### Related ADRs ###

* [ADR-000002](../adrs/ADR-000002-multi-project-modular-architecture.md)
* [ADR-000004](../adrs/ADR-000004-custom-blocking-deque-connection-pool.md)
