# USAGE-GUIDE-000001: Atepoztli SQL Support Usage Guide #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## 1. System Overview & Value Proposition ##

* **Purpose & Business Value:** `atepoztli-sql_support` provides a clean, lightweight Java 17 API for executing SQL queries, updates, and stored procedures against MySQL, PostgreSQL, and AWS Aurora DSQL. It eliminates raw JDBC resource-management boilerplate while avoiding ORM overhead, and includes a built-in connection pool with automatic stale-connection recovery.
* **Target Audience & Role Taxonomy:**
  * **Backend Application Developers:** Integrate `sql_support_specifications` and a database driver module (`sql_support_mysql`, `sql_support_postgres`, or `sql_support_aurora_dsql`) to run pooled or standalone SQL operations.
  * **QA / Test Engineers:** Use `sql_support_testing` (`ConnectionPoolMock`) to write fast, isolated unit tests for data-access code without live database dependencies.

## 2. Prerequisites & Onboarding Setup ##

* **System Environment Baseline:**
  * Java 17 or higher.
  * Gradle or Maven configured to resolve artifacts from AWS CodeArtifact (`makech-technology-maven-repository` in `us-east-2`).
* **Dependency Setup (Gradle Kotlin DSL example):**

```kotlin
dependencies {
    implementation("org.makechtec.software:sql_support_specifications:3.0.9-BETA")
    // Choose the driver module(s) your service uses:
    implementation("org.makechtec.software:sql_support_postgres:1.0.2-RELEASE")
    // implementation("org.makechtec.software:sql_support_mysql:1.0.0-RELEASE")
    // implementation("org.makechtec.software:sql_support_aurora_dsql:1.0.2-RELEASE")

    testImplementation("org.makechtec.software:sql_support_testing:1.0.3-BETA")
}
```

## 3. Core Operational Workflows (Day-One Execution) ##

### 3.1 Pooled Query Execution (Recommended) ###

1. **Create `ConnectionInformation`:**

```java
var credentials = new ConnectionInformation("user", "password", "localhost", "5432", "mydb");
```

2. **Initialize and Boot `ConnectionPool`:**

```java
// For PostgreSQL:
var pool = new ConnectionPool(4, new PostgresPooledConnectionCreator(credentials));
// For MySQL: new MySQLPooledConnectionCreator(credentials)
// For Aurora DSQL: new AuroraPostgresPooledConnectionCreator("cluster-endpoint", "admin")

pool.boot();
```

3. **Execute Queries with `WithPoolEngine<T>`:**

```java
record UserDto(int id, String name) {}

UserDto user = new WithPoolEngine<UserDto>(pool)
    .isPrepared()
    .queryString("SELECT id, name FROM users WHERE id = ?")
    .addParamAtPosition(1, 10, ParamType.TYPE_INTEGER)
    .run(rs -> rs.next() ? new UserDto(rs.getInt("id"), rs.getString("name")) : null);
```

4. **Execute Updates & Generated-Key Inserts:**

```java
new WithPoolEngine<Void>(pool)
    .isPrepared()
    .queryString("UPDATE users SET name = ? WHERE id = ?")
    .addParamAtPosition(1, "Alice", ParamType.TYPE_STRING)
    .addParamAtPosition(2, 10, ParamType.TYPE_INTEGER)
    .update();

long newId = new WithPoolEngine<Long>(pool)
    .isPrepared()
    .queryString("INSERT INTO users(name) VALUES (?)")
    .addParamAtPosition(1, "Bob", ParamType.TYPE_STRING)
    .updateWithGeneratedKey(keys -> keys.next() ? keys.getLong(1) : 0L);
```

### 3.2 PostgreSQL SELECT Query Formatting ###

```java
String sql = new PostgresSelectQueryFormatter()
    .columns("id", "name")
    .schema("my_app_schema")
    .table("users")
    .where("id = ?")
    .get();
// Result: "SELECT id, name FROM my_app_schema.users WHERE id = ? ;"
```

### 3.3 Unit Testing with `ConnectionPoolMock` ###

```java
var poolMock = new ConnectionPoolMock();
var resultSetMock = Mockito.mock(ResultSet.class);
when(resultSetMock.next()).thenReturn(true);
when(resultSetMock.getString("name")).thenReturn("Alice");

poolMock.setResultSetMock(resultSetMock);
poolMock.initializeDefaultMockNativeConnection();

String name = new WithPoolEngine<String>(poolMock)
    .isPrepared()
    .queryString("SELECT name FROM users WHERE id = ?")
    .addParamAtPosition(1, 1, ParamType.TYPE_INTEGER)
    .run(rs -> rs.next() ? rs.getString("name") : null);
```

## 4. Risk Management, Fallbacks & Operational Boundaries ##

* **Known System Limits & Constraints:**
  * `ConnectionPool.boot()` must be called once before any `WithPoolEngine` execution.
  * Every `ConnectionPool.provide()` executes a lightweight `SELECT 1;` health check before lending a connection.
  * `updateWithGeneratedKey` requires `.isPrepared()`; otherwise it logs an error and returns `0L`.
  * `AuroraPostgresPooledConnectionCreator` expects `software.amazon.dsql.jdbc.DSQLConnector` to be present on the runtime classpath.
* **Troubleshooting & Fallback Protocols:**

| Symptom / Error | Likely Cause | Remediation |
| :--- | :--- | :--- |
| `SQLException: The pool is empty...` | `pool.boot()` was not called | Call `pool.boot()` during application startup |
| `RuntimeException: Connection is not usable` | `SELECT 1;` failed during `boot()` | Check DB host/port, credentials, and network/VPC access |
| `ClassNotFoundException` on `create()` | Missing JDBC driver on classpath | Add `sql_support_mysql`, `sql_support_postgres`, or Aurora DSQL connector dependency |
| `NullPointerException` in `ConnectionPoolMock` | `setResultSetMock(...)` not called before `initializeDefaultMockNativeConnection()` | Always call `setResultSetMock(rsMock)` first |

## 5. Performance Tracking & Continuous Improvement ##

* **Operational Metrics:**
  * Monitor `pool.availableConnections()` to verify connections are not leaking under load.
  * Tune `quantityOfConnections` passed to `ConnectionPool` to match service concurrency and database connection limits.
* **Support & Escalation:**
  * Report bugs, driver compatibility issues, or feature requests via issues in `MakechTec/atepoztli-sql_support_bundle`.

You may use the following guides to enrich the content:

- [markdown-syntax-guide](../../templates/guides/markdown-syntax-guide.md)
- [mermaid-diagramming-guide](../../templates/guides/mermaid-diagramming-guide.md)
