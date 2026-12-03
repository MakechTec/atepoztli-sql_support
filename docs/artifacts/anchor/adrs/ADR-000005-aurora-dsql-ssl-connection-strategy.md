# ADR-000005: AWS Aurora DSQL SSL Direct Connection Strategy #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

AWS Aurora DSQL uses PostgreSQL-compatible wire protocol semantics but requires IAM/DSQL-specific JDBC connection URLs (`jdbc:aws-dsql:postgresql://`) and strict TLS settings (`sslmode=verify-full`, `sslNegotiation=direct`, `DefaultJavaSSLFactory`), without traditional static database passwords (`ConnectionInformation` host/port/password model).

## Decision ##

Create a dedicated `sql_support_aurora_dsql` subproject implementing `PooledConnectionCreator` and `PooledConnection`:

* **`AuroraPostgresPooledConnectionCreator(String endpoint, String user)`:**
  * Loads `software.amazon.dsql.jdbc.DSQLConnector`.
  * Constructs `jdbc:aws-dsql:postgresql://<endpoint>/postgres?user=<user>`.
  * Enforces SSL properties: `sslmode=verify-full`, `sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory`, `sslNegotiation=direct`.
* **`AuroraPostgresPooledConnection(Connection nativeConnection)`:**
  * Implements `PooledConnection` with `SELECT 1;` usability probing.

## Consequences ##

* **Positive:**
  * Isolates Aurora DSQL connection mechanics and dependencies from standard PostgreSQL (`sql_support_postgres`) and core specifications.
  * Integrates seamlessly with `ConnectionPool` and `WithPoolEngine<T>`.
* **Negative / Risks:**
  * Assumes the Aurora DSQL JDBC driver (`software.amazon.dsql.jdbc.DSQLConnector`) is provided on the runtime classpath by the consuming application (not declared as a direct Maven dependency in `sql_support_aurora_dsql/build.gradle`, which declares `mysql-connector-j` and `postgresql`).
  * Targets the `postgres` database name by convention in the JDBC URL.
