# COMPONENT-000003: PostgreSQL Support (`sql_support_postgres`) #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

`sql_support_postgres` (`org.makechtec.software:sql_support_postgres:1.0.2-RELEASE`) provides PostgreSQL JDBC integration on top of `org.postgresql:postgresql:42.7.5`. It includes pooled connection management, a dedicated non-pooled PostgreSQL engine and caller, and a PostgreSQL schema-qualified `SELECT` query formatter.

### Class Inventory (`org.makechtec.software.sql_support`) ###

| Class / Record | Implements | Responsibility |
| :--- | :--- | :--- |
| `PostgresConnectionFactory` | — | Loads `org.postgresql.Driver` and opens `jdbc:postgresql://<hostname>:<port>/<database>` connections with detailed error logging |
| `PostgresPooledConnection` | `PooledConnection` | Wraps `java.sql.Connection`; validates liveness via `SELECT 1;` in `isUsable()` |
| `PostgresPooledConnectionCreator` | `PooledConnectionCreator` | Creates `PostgresPooledConnection` instances using `PostgresConnectionFactory` |
| `PostgresEngine<T>` | `SQLEngineBuilder<T>` | Non-pooled fluent engine delegating to `PostgresCaller<T>` |
| `PostgresCaller<T>` | — | Executes `execute`, `update`, and `updateWithGeneratedKey` on fresh connections from `PostgresConnectionFactory` |
| `PostgresSelectQueryFormatter` | `SQLSelectQueryFormatter` | Builds `SELECT <cols> FROM <schema>.<table> WHERE ... [restOfQuery];` statements with `AND`/`OR` `WhereClause` ordering |

### Component Integration ###

```mermaid
flowchart LR
    App[Consumer Application] --> Pool[ConnectionPool]
    App --> PgEng[PostgresEngine]
    App --> Fmt[PostgresSelectQueryFormatter]
    Pool --> PgCreator[PostgresPooledConnectionCreator]
    PgCreator --> Factory[PostgresConnectionFactory]
    PgCreator --> PgPooled[PostgresPooledConnection]
    PgEng --> PgCaller[PostgresCaller]
    PgCaller --> Factory
    Factory --> PgDriver[(PostgreSQL JDBC 42.7.5)]
```

### Verification & Tests ###

* `PostgresSelectQueryFormatterTest`: Validates formatted output `SELECT id, name FROM my_app_schema.users WHERE id = ? ;`.

### Related ADRs ###

* [ADR-000002](../adrs/ADR-000002-multi-project-modular-architecture.md)
* [ADR-000003](../adrs/ADR-000003-fluent-builder-and-functional-callback-execution.md)
* [ADR-000004](../adrs/ADR-000004-custom-blocking-deque-connection-pool.md)
