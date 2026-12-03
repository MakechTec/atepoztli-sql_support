# COMPONENT-000005: SQL Support Testing (`sql_support_testing`) #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

`sql_support_testing` (`org.makechtec.software:sql_support_testing:1.0.3-BETA`) provides Mockito-backed test doubles for `sql_support_specifications`, enabling consumer services to unit-test `WithPoolEngine<T>` queries, prepared statements, parameter binding, and exception handling without a live database.

### Class Inventory (`org.makechtec.software.sql_support_testing.connection_pool`) ###

| Class | Extends | Responsibility |
| :--- | :--- | :--- |
| `ConnectionPoolMock` | `ConnectionPool` | Overrides `provide(PoolConnectionBorrower)` to supply a mocked `PooledConnection` and `Connection` (`PreparedStatement` / `Statement`), or throw a configured `exceptionToForce` |

### Public API of `ConnectionPoolMock` ###

| Method | Description |
| :--- | :--- |
| `ConnectionPoolMock()` | Initializes parent `ConnectionPool(1, ...)` without requiring `boot()` |
| `setResultSetMock(ResultSet)` | Registers the `ResultSet` mock returned by statement execution |
| `initializeDefaultMockNativeConnection()` | Configures default Mockito `Connection`, `PreparedStatement`, and `Statement` stubs wired to `resultSetMock` |
| `setExceptionToForce(Exception)` | Forces `provide()` to throw `SQLException`, `ClassNotFoundException`, `InstantiationException`, or `IllegalAccessException` |
| `setNativeConnection(Connection)` / `getNativeConnection()` | Overrides or inspects the mocked `Connection` |

### Verification & Tests ###

* `ConnectionPoolMockTest`: Exercises `WithPoolEngine<String>` across non-prepared, prepared, query-string, and parameterized (`ParamType.TYPE_INTEGER`) executions.

### Related ADRs ###

* [ADR-000002](../adrs/ADR-000002-multi-project-modular-architecture.md)
* [ADR-000007](../adrs/ADR-000007-dedicated-testing-subproject-with-pool-mock.md)
