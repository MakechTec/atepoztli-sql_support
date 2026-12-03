# ADR-000004: Custom BlockingDeque Connection Pool with Usability Validation #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

Opening a fresh JDBC connection on every query (as done by `SQLSupport` / `MysqlEngine` / `PostgresEngine`) incurs significant TCP/TLS and authentication latency. At the same time, pulling a heavy third-party pool (e.g., HikariCP) was avoided in favor of a zero-dependency pool tailored to `PooledConnection` abstractions, including cloud-native connectors like AWS Aurora DSQL.

## Decision ##

Implement `ConnectionPool` in `sql_support_specifications` backed by a `java.util.concurrent.LinkedBlockingDeque<PooledConnection>` and the `PooledConnection` / `PooledConnectionCreator` / `PoolConnectionBorrower` contracts:

```mermaid
flowchart LR
    boot[boot: create N connections] --> checkBoot{isUsable?}
    checkBoot -- Yes --> deque[(LinkedBlockingDeque)]
    checkBoot -- No --> failBoot[Throw RuntimeException]

    provide[provide borrower] --> take[takeFirst / takeLast]
    take --> checkUse{isUsable?}
    checkUse -- No --> closeRegen[close + regenerateConnection + re-take]
    checkUse -- Yes --> borrow[borrowConnection]
    closeRegen --> borrow
    borrow -- Success --> giveBack[giveBack to deque]
    borrow -- SQLException --> errRegen[close + regenerateConnection + rethrow]
```

* **Boot validation:** `boot()` creates `quantityOfConnections` via `PooledConnectionCreator.create()` and verifies `connection.isUsable()` (implemented by drivers as `SELECT 1;`).
* **Alternating deque borrowing:** `getFromPool()` alternates `takeFirst()` / `takeLast()` based on `deque.size() % 2 != 0` to distribute connection reuse.
* **Pre-borrow usability check:** Before invoking `borrower.borrowConnection(connection)`, `provide()` checks `connection.isUsable()`. If stale, it closes the connection, calls `regenerateConnection()`, and borrows a fresh connection.
* **Error recovery:** If `borrower.borrowConnection(connection)` throws `SQLException`, the pool closes the failed connection, regenerates a replacement, and rethrows the exception.

## Consequences ##

* **Positive:**
  * No external connection-pool library dependency.
  * Automatically recovers from idle-timeout or network-dropped connections both before borrowing and on SQL failure.
  * Works uniformly across MySQL, PostgreSQL, Aurora DSQL, and `ConnectionPoolMock`.
* **Negative / Risks:**
  * `isUsable()` executes a synchronous `SELECT 1;` round-trip on every `provide()` call, adding one lightweight query per borrow.
  * `boot()` must be called explicitly before `provide()`; otherwise `provide()` throws `SQLException`.
