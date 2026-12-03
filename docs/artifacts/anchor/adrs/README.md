# ADR-INDEX: Atepoztli SQL Support Architecture Decisions #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Summary ##

This index catalogs all Architectural Decision Records (ADRs) for the `sql_support` multi-project library (`MakechTec/atepoztli-sql_support_bundle`). It tracks foundational runtime choices, the multi-module split between core specifications and vendor drivers, query execution and connection pooling mechanisms, AWS Aurora DSQL integration, artifact publishing, and testing doubles.

## Proposed ADR list ##

| ADR | Title | Decision area | Status | Target gate | Driving source |
| :--- | :--- | :--- | :---: | :---: | :--- |
| [ADR-000001](ADR-000001-java-17-toolchain-and-dependencies.md) | Java 17 Toolchain and Minimal Dependency Footprint | Foundation | Accepted | v2.x–v3.x | `gradle/libs.versions.toml`, `build.gradle*` |
| [ADR-000002](ADR-000002-multi-project-modular-architecture.md) | Multi-Project Modular Architecture | Architecture style | Accepted | v3.0.4+ | `settings.gradle`, commit `45302a0` |
| [ADR-000003](ADR-000003-fluent-builder-and-functional-callback-execution.md) | Fluent Builder and Functional Callback Execution Model | API design | Accepted | v1.3.2–v3.x | `SQLEngineBuilder`, `ProducerByCall`, `ParamType` |
| [ADR-000004](ADR-000004-custom-blocking-deque-connection-pool.md) | Custom BlockingDeque Connection Pool with Usability Validation | Resource management | Accepted | v3.0.0+ | `ConnectionPool`, `PooledConnection`, commit `a22af3a` |
| [ADR-000005](ADR-000005-aurora-dsql-ssl-connection-strategy.md) | AWS Aurora DSQL SSL Direct Connection Strategy | Cloud driver integration | Accepted | v1.0.2-RELEASE | `sql_support_aurora_dsql` |
| [ADR-000006](ADR-000006-codeartifact-and-github-packages-publishing.md) | AWS CodeArtifact and GitHub Packages Publishing Strategy | Build & release | Accepted | v3.x | `publish.sh`, `gradle-publish.yml` |
| [ADR-000007](ADR-000007-dedicated-testing-subproject-with-pool-mock.md) | Dedicated Testing Subproject with Mockito-Backed ConnectionPoolMock | Testing strategy | Accepted | v1.0.3-BETA | `sql_support_testing`, `ConnectionPoolMock` |

## Reading order ##

1. Begin with [ADR-000001](ADR-000001-java-17-toolchain-and-dependencies.md) and [ADR-000002](ADR-000002-multi-project-modular-architecture.md) to understand the Java 17 runtime baseline and how `sql_support_specifications` decouples contracts from driver and testing subprojects.
2. Read [ADR-000003](ADR-000003-fluent-builder-and-functional-callback-execution.md) to see how `SQLEngineBuilder`, `StatementInformation`, `ParamType`, and `ProducerByCall` standardize query construction without reflection or ORM overhead.
3. Review [ADR-000004](ADR-000004-custom-blocking-deque-connection-pool.md) for the connection pooling lifecycle, pre-borrow `isUsable()` validation, and automatic regeneration on SQL errors.
4. Read [ADR-000005](ADR-000005-aurora-dsql-ssl-connection-strategy.md) for Aurora DSQL's passwordless endpoint/user connector and enforced SSL configuration.
5. Finish with [ADR-000006](ADR-000006-codeartifact-and-github-packages-publishing.md) and [ADR-000007](ADR-000007-dedicated-testing-subproject-with-pool-mock.md) to understand independent module publishing and consumer unit-testing support.

## Traceability to open decisions ##

| Open decision | Covered by |
| :--- | :--- |
| D-01 Java runtime and dependency baseline | ADR-000001 |
| D-02 Separation of core specs from JDBC drivers | ADR-000002 |
| D-03 Query parameterization and result mapping model | ADR-000003 |
| D-04 Connection pooling and stale-connection recovery | ADR-000004 |
| D-05 AWS Aurora DSQL connector and SSL configuration | ADR-000005 |
| D-06 Multi-module versioning and Maven repository publishing | ADR-000006 |
| D-07 Consumer testability without live SQL databases | ADR-000007 |
| D-08 Implementation of `QueryFormatterFacade` and MySQL formatter | Tracked, not yet an ADR — `QueryFormatterFacade` is currently empty |
| D-09 Consolidation of `QueryCaller`, `ProducerCallEngine`, and `SQLSupport` legacy APIs | Tracked, not yet an ADR — retained for backward compatibility |
