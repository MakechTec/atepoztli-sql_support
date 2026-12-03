# CONTRACT-000001: SQL Support Public Java API & Artifact Contract #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## System Integration Overview ##

* **Target Interface:** `org.makechtec.software:sql_support_*` Java 17 Library Suite
* **Purpose:** Public compile-time and runtime contract for Java backend applications integrating with MySQL, PostgreSQL, and AWS Aurora DSQL via `sql_support_specifications`, vendor driver modules, and `sql_support_testing`.
* **Artifact Repository (AWS CodeArtifact):** `https://makech-technology-879381274336.d.codeartifact.us-east-2.amazonaws.com/maven/makech-technology-maven-repository/`
* **Runtime Baseline:** Java 17+ (`JavaLanguageVersion.of(17)`)

## 1. Security & Authentication Policy ##

Consuming applications supply database credentials or IAM-authenticated endpoints through explicit value objects; the library does not store or hardcode credentials.

| Target Database | Credential / Auth Mechanism | Required Transport Security |
| :--- | :--- | :--- |
| **MySQL** (`sql_support_mysql`) | `ConnectionInformation(user, password, hostname, port, database)` | JDBC URL `jdbc:mysql://<host>:<port>/<db>` |
| **PostgreSQL** (`sql_support_postgres`) | `ConnectionInformation(user, password, hostname, port, database)` | JDBC URL `jdbc:postgresql://<host>:<port>/<db>` |
| **AWS Aurora DSQL** (`sql_support_aurora_dsql`) | `AuroraPostgresPooledConnectionCreator(endpoint, user)` via `DSQLConnector` | Enforced `sslmode=verify-full`, `sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory`, `sslNegotiation=direct` |

> [!IMPORTANT]
> Never commit `sqlconnection.properties` or plaintext database credentials into source control. Supply `ConnectionInformation` from environment variables or a secrets manager at runtime.

## 2. Request Contract Specification (Artifacts & Public Java API) ##

### 2.1 Maven / Gradle Artifact Coordinates ###

| Module | Group ID | Artifact ID | Version | Scope |
| :--- | :--- | :--- | :---: | :--- |
| Core Specifications | `org.makechtec.software` | `sql_support_specifications` | `3.0.9-BETA` | `implementation` |
| MySQL Driver Support | `org.makechtec.software` | `sql_support_mysql` | `1.0.0-RELEASE` | `implementation` |
| PostgreSQL Driver Support | `org.makechtec.software` | `sql_support_postgres` | `1.0.2-RELEASE` | `implementation` |
| Aurora DSQL Support | `org.makechtec.software` | `sql_support_aurora_dsql` | `1.0.2-RELEASE` | `implementation` |
| Testing Mocks | `org.makechtec.software` | `sql_support_testing` | `1.0.3-BETA` | `testImplementation` |

### 2.2 `SQLEngineBuilder<T>` Execution Contract ###

Consumers build and execute queries through `WithPoolEngine<T>(ConnectionPool)`, `MysqlEngine<T>(ConnectionInformation)`, or `PostgresEngine<T>(ConnectionInformation)`:

| Method | Parameters | Behavior |
| :--- | :--- | :--- |
| `isPrepared()` | — | Enables `PreparedStatement` mode (required for `addParamAtPosition` and `updateWithGeneratedKey`) |
| `queryString(String)` | SQL text | Sets the SQL statement or stored procedure call |
| `addParamAtPosition(int, Object, ParamType)` | 1-based index, value, `ParamType` | Binds typed parameter (`TYPE_STRING`, `TYPE_INTEGER`, `TYPE_FLOAT`, `TYPE_LONG`, `TYPE_BIG_DECIMAL`, `TYPE_DOUBLE`, `TYPE_BINARY_STRING`, `TYPE_BINARY_SINGLE`, `TYPE_BOOLEAN`, `TYPE_TIMESTAMP`, `TYPE_UUID`) |
| `run(ProducerByCall<T>)` | `ResultSet -> T` lambda | Executes query and returns mapped result `T` |
| `update()` | — | Executes `INSERT`, `UPDATE`, or `DELETE` via `executeUpdate()` |
| `updateWithGeneratedKey(ProducerByCall<Long>)` | `ResultSet -> Long` lambda | Executes prepared update with `Statement.RETURN_GENERATED_KEYS` |

```java
var pool = new ConnectionPool(4, new PostgresPooledConnectionCreator(connectionInfo));
pool.boot();

Dto result = new WithPoolEngine<Dto>(pool)
    .isPrepared()
    .queryString("SELECT id, name FROM users WHERE id = ?")
    .addParamAtPosition(1, 42, ParamType.TYPE_INTEGER)
    .run(rs -> {
        rs.next();
        return new Dto(rs.getInt("id"), rs.getString("name"));
    });
```

## 3. Response Schema & Error Handling Contract ##

Consumers receive typed results `T` produced by `ProducerByCall<T>` and must handle checked exceptions propagated by the engine and pool contracts.

| Exception / Condition | Origin | Handling Instruction |
| :--- | :--- | :--- |
| `SQLException` ("The pool is empty...") | `ConnectionPool.provide()` | Ensure `pool.boot()` was called before executing queries |
| `SQLException` (SQL / connection error) | JDBC driver / `ConnectionPool` | Pool closes failed connection, regenerates a replacement, and rethrows `SQLException` |
| `RuntimeException` ("Connection is not usable") | `ConnectionPool.boot()` | Verify database reachability, credentials, and `SELECT 1;` permissions |
| `ClassNotFoundException` / `InstantiationException` / `IllegalAccessException` | Driver loading | Ensure the corresponding JDBC driver (`mysql-connector-j`, `postgresql`, or `DSQLConnector`) is on the runtime classpath |
| `0L` return from `updateWithGeneratedKey` | `CallExecutor` / `CallExecutorWithPool` | Occurs if `isPrepared()` was not called prior to `updateWithGeneratedKey` |

## 4. Reliability & Pooling Policies ##

* **Pool Initialization:** `ConnectionPool.boot()` eagerly opens `quantityOfConnections` connections and verifies each with `isUsable()` (`SELECT 1;`).
* **Pre-Borrow Health Check:** Every `ConnectionPool.provide()` call validates `connection.isUsable()` before lending; stale connections are closed and replaced automatically.
* **Error Recovery:** On `SQLException` inside `PoolConnectionBorrower.borrowConnection`, the pool closes the broken connection and invokes `regenerateConnection()` to preserve pool capacity.
* **Resource Closure:** `ResultSet`, `Statement`, and `PreparedStatement` instances created by `CallExecutorWithPool`, `CallExecutor`, and `PostgresCaller` are closed automatically after `ProducerByCall.produce(...)` completes.
