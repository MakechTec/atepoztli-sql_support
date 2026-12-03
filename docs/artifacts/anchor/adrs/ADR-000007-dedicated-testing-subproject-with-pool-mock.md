# ADR-000007: Dedicated Testing Subproject with Mockito-Backed ConnectionPoolMock #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

Services using `WithPoolEngine<T>` and `ConnectionPool` need to unit-test their SQL data-access layers (query building, parameter binding, `ProducerByCall` mapping, and `SQLException` handling) without spinning up live MySQL, PostgreSQL, or Aurora DSQL instances in fast CI pipelines.

## Decision ##

Provide a dedicated `sql_support_testing` subproject (`build.gradle.kts`) containing `ConnectionPoolMock` (extending `ConnectionPool`):

* Overrides `provide(PoolConnectionBorrower)` to bypass `LinkedBlockingDeque` and `boot()`.
* Provides `initializeDefaultMockNativeConnection()` to wire Mockito mocks for `Connection`, `PreparedStatement`, `Statement`, and a caller-supplied `ResultSet` mock (`setResultSetMock(ResultSet)`).
* Supports fault injection via `setExceptionToForce(Exception)` for `SQLException`, `ClassNotFoundException`, `InstantiationException`, and `IllegalAccessException`.

## Consequences ##

* **Positive:**
  * Consumers can test `WithPoolEngine<T>` flows (prepared, non-prepared, parameterized, and error paths) with zero database infrastructure.
  * Production artifacts remain completely free of Mockito dependencies.
* **Negative / Risks:**
  * `ConnectionPoolMock` does not validate SQL syntax or actual database behavior; real-database integration tests (such as `WithPoolEngineTest` gated by `isRealConnection=true`) are still required for end-to-end verification.
  * `initializeDefaultMockNativeConnection()` requires `setResultSetMock(...)` to be called beforehand because it configures `doNothing().when(resultSetMock).close()`.
