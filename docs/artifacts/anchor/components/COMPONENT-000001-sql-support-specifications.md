# COMPONENT-000001: SQL Support Specifications (`sql_support_specifications`) #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

`sql_support_specifications` (`org.makechtec.software:sql_support_specifications:3.0.9-BETA`) is the foundational module of `sql_support`. It defines the core abstractions, fluent query-engine builders, typed statement parameter models, thread-safe connection pool, query-formatting contracts, and legacy non-pooled query executors shared by all driver and testing subprojects.

### Package & Class Inventory ###

| Package | Class / Interface / Record | Role |
| :--- | :--- | :--- |
| `org.makechtec.software.sql_support` | `ConnectionInformation` | Record holding `user`, `password`, `hostname`, `port`, `database` |
| `org.makechtec.software.sql_support` | `ConnectionPool` | `LinkedBlockingDeque`-backed pool with `boot()`, `provide()`, `giveBack()`, `availableConnections()` |
| `org.makechtec.software.sql_support` | `PooledConnection` | Interface for pooled JDBC wrappers (`isUsable()`, `nativeConnection()`, `close()`) |
| `org.makechtec.software.sql_support` | `PooledConnectionCreator` | Functional factory interface `create()` |
| `org.makechtec.software.sql_support` | `PoolConnectionBorrower` | Functional callback interface `borrowConnection(PooledConnection)` |
| `org.makechtec.software.sql_support` | `WithPoolEngine<T>` | Pooled implementation of `SQLEngineBuilder<T>` delegating to `CallExecutorWithPool<T>` |
| `org.makechtec.software.sql_support` | `SQLSupport` | Legacy non-pooled MySQL connection/transaction runner (`runSQLQuery`, `runSQLTransaction`) |
| `org.makechtec.software.sql_support` | `SQLQuery` | Functional interface `execute(Connection)` used by `SQLSupport` |
| `org.makechtec.software.sql_support.commons` | `SQLEngineBuilder<T>` | Fluent builder contract (`isPrepared`, `queryString`, `addParamAtPosition`, `run`, `update`, `updateWithGeneratedKey`) |
| `org.makechtec.software.sql_support.commons.properties` | `PropertyLoader` | Lazy `.properties` file loader (`db_hostname`, `db_port`, `db_name`, `db_user`, `db_password`) |
| `org.makechtec.software.sql_support.executor` | `CallExecutorWithPool<P>` | Executes queries/updates/generated-key inserts via `ConnectionPool` |
| `org.makechtec.software.sql_support.query_call_mechanism` | `CallExecutor<P>`, `ProducerByCall<P>`, `ProducerCallEngine<P>` | Non-pooled query execution via `SQLSupport` and result mapping callback |
| `org.makechtec.software.sql_support.query_process` | `QueryCaller`, `QueryConsumer` | Legacy void-consumer query caller (`call`, `callUpdate`) |
| `org.makechtec.software.sql_support.query_process.statement` | `StatementInformation`, `QueryParam<T>`, `ParamType` | Statement metadata builder and 11-type JDBC parameter enum |
| `org.makechtec.software.sql_support.format` | `SQLSelectQueryFormatter`, `WhereClause`, `WhereClauseType`, `QueryFormatterFacade` | SELECT query formatter contract and `WHERE` clause model (`QueryFormatterFacade` is a placeholder) |

### Pooled Query Execution Flow ###

```mermaid
sequenceDiagram
    participant Client
    participant Engine as WithPoolEngine
    participant Exec as CallExecutorWithPool
    participant Pool as ConnectionPool
    participant Conn as PooledConnection

    Client->>Engine: isPrepared().queryString(...).addParamAtPosition(...).run(producer)
    Engine->>Exec: execute(producer)
    Exec->>Pool: provide(borrower)
    Pool->>Conn: isUsable()
    alt Connection stale
        Pool->>Conn: close()
        Pool->>Pool: regenerateConnection()
    end
    Pool->>Exec: borrowConnection(conn)
    Exec->>Conn: nativeConnection()
    Exec-->>Client: mapped result T
    Pool->>Pool: giveBack(conn)
```

### Supported `ParamType` Mappings ###

| `ParamType` | JDBC Binding | Expected Java Value Type |
| :--- | :--- | :--- |
| `TYPE_STRING` | `setString` | `String` |
| `TYPE_INTEGER` | `setInt` | `int` / `Integer` |
| `TYPE_FLOAT` | `setFloat` | `float` / `Float` |
| `TYPE_LONG` | `setLong` | `long` / `Long` |
| `TYPE_BIG_DECIMAL` | `setBigDecimal` | `BigDecimal` |
| `TYPE_DOUBLE` | `setDouble` | `double` / `Double` |
| `TYPE_BINARY_STRING` | `setBytes` | `byte[]` |
| `TYPE_BINARY_SINGLE` | `setByte` | `byte` / `Byte` |
| `TYPE_BOOLEAN` | `setBoolean` | `boolean` / `Boolean` |
| `TYPE_TIMESTAMP` | `setTimestamp` | `java.sql.Timestamp` |
| `TYPE_UUID` | `setObject(..., Types.OTHER)` | `UUID` / `Object` |

### Related ADRs ###

* [ADR-000001](../adrs/ADR-000001-java-17-toolchain-and-dependencies.md)
* [ADR-000002](../adrs/ADR-000002-multi-project-modular-architecture.md)
* [ADR-000003](../adrs/ADR-000003-fluent-builder-and-functional-callback-execution.md)
* [ADR-000004](../adrs/ADR-000004-custom-blocking-deque-connection-pool.md)
