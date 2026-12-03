# ADR-000003: Fluent Builder and Functional Callback Execution Model #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

Raw JDBC requires verbose boilerplate for opening connections, creating `Statement` or `PreparedStatement` instances, binding typed parameters, mapping `ResultSet` rows, and closing resources in the right order. Conversely, full ORM frameworks introduce reflection overhead, proxy generation, and implicit query generation that obscure SQL execution.

## Decision ##

Adopt a **fluent builder + functional callback** pattern centered on `SQLEngineBuilder<T>`, `StatementInformation`, `ParamType`, and `ProducerByCall<P>`:

1. **Fluent Builder (`SQLEngineBuilder<T>`):** Implemented by `WithPoolEngine<T>`, `MysqlEngine<T>`, and `PostgresEngine<T>` to configure `isPrepared()`, `queryString(String)`, and `addParamAtPosition(int, Object, ParamType)` before executing `run(ProducerByCall<T>)`, `update()`, or `updateWithGeneratedKey(ProducerByCall<Long>)`.
2. **Explicit Typed Parameter Enum (`ParamType`):** Supports 11 explicit JDBC types (`TYPE_STRING`, `TYPE_INTEGER`, `TYPE_FLOAT`, `TYPE_LONG`, `TYPE_BIG_DECIMAL`, `TYPE_DOUBLE`, `TYPE_BINARY_STRING`, `TYPE_BINARY_SINGLE`, `TYPE_BOOLEAN`, `TYPE_TIMESTAMP`, `TYPE_UUID`) bound via switch expressions without runtime reflection.
3. **Functional Result Mapping (`ProducerByCall<P>`):** Callers supply a lambda `(ResultSet resultSet) -> T` that consumes the `ResultSet` while the executor manages statement and `ResultSet` lifecycle closure.

## Consequences ##

* **Positive:**
  * Zero reflection in production query execution and result mapping.
  * Consistent API across pooled (`WithPoolEngine`), MySQL (`MysqlEngine`), and PostgreSQL (`PostgresEngine`) engines.
  * Clean separation between SQL statement construction (`StatementInformation`) and execution (`CallExecutorWithPool`, `CallExecutor`, `PostgresCaller`).
* **Negative / Risks:**
  * Parameter binding logic (`switch (param.type())`) is duplicated across `CallExecutorWithPool`, `CallExecutor`, `QueryCaller`, and `PostgresCaller`; adding a new `ParamType` requires updating all four places.
  * `StatementInformation` stores parameters in a `HashSet<QueryParam<?>>`, which relies on distinct `(position, value, type)` entries and does not enforce positional uniqueness on duplicate positions.
