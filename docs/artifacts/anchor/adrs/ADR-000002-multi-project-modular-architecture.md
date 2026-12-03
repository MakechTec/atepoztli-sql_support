# ADR-000002: Multi-Project Modular Architecture #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

Earlier versions of `sql_support` (up to `3.0.3-BETA`) shipped as a single monolithic artifact (`org.makechtec.software:sql_support`). As support expanded across MySQL, PostgreSQL, AWS Aurora DSQL, and testing utilities, bundling all JDBC drivers (`mysql-connector-j`, `postgresql`, `DSQLConnector`) and test mocking dependencies (`mockito-core`) into a single JAR forced every consumer to pull unused drivers and test libraries into production classpaths.

## Decision ##

Split the repository into five Gradle subprojects declared in `settings.gradle` under root project `sql_support`:

```mermaid
flowchart TB
    specs[sql_support_specifications]
    mysql[sql_support_mysql]
    postgres[sql_support_postgres]
    aurora[sql_support_aurora_dsql]
    testing[sql_support_testing]

    mysql --> specs
    postgres --> specs
    aurora --> specs
    testing --> specs
```

1. **`sql_support_specifications`**: Core interfaces, builders, connection pool, statement/parameter abstractions, query formatters, and legacy non-pooled callers. Zero vendor JDBC driver dependencies.
2. **`sql_support_mysql`**: MySQL-specific `MysqlEngine`, `MySQLPooledConnection`, and `MySQLPooledConnectionCreator` depending on `com.mysql:mysql-connector-j:9.3.0`.
3. **`sql_support_postgres`**: PostgreSQL-specific `PostgresEngine`, `PostgresCaller`, `PostgresConnectionFactory`, `PostgresPooledConnection`, `PostgresPooledConnectionCreator`, and `PostgresSelectQueryFormatter` depending on `org.postgresql:postgresql:42.7.5`.
4. **`sql_support_aurora_dsql`**: AWS Aurora DSQL `AuroraPostgresPooledConnection` and `AuroraPostgresPooledConnectionCreator` using `software.amazon.dsql.jdbc.DSQLConnector`.
5. **`sql_support_testing`**: `ConnectionPoolMock` for unit testing without live databases.

## Consequences ##

* **Positive:**
  * Consumers depend only on `sql_support_specifications` plus the specific database driver module(s) they use.
  * Testing utilities (`mockito-core`) are isolated in `sql_support_testing` and can be scoped to `testImplementation` in consumer builds.
  * Each module can evolve and be versioned independently.
* **Negative / Risks:**
  * Coordinating breaking changes in `sql_support_specifications` requires republishing dependent driver modules.
  * Legacy `SQLSupport` in `sql_support_specifications` still references `"com.mysql.cj.jdbc.Driver"` directly, which remains as backward-compatible legacy code.
