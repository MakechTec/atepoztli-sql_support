# DEV-GUIDE-000001: Architecture & Engineering Onboarding Blueprint #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## 1. Executive Context & Financial Guardrails ##

* **Product Objectives:** `atepoztli-sql_support` (`MakechTec/atepoztli-sql_support_bundle`) is a lightweight, modular Java 17 JDBC utility library providing fluent query execution, explicit typed parameter binding, and custom connection pooling for MySQL, PostgreSQL, and AWS Aurora DSQL without heavy ORM or framework dependencies.
* **Resource & Dependency Guardrails:**
  * **Zero-ORM Footprint:** Avoids reflection-heavy entity mappers and Spring/Hibernate runtime trees.
  * **Modular Classpath Isolation:** Consumers pull only `sql_support_specifications` plus the specific database driver module(s) they require (`sql_support_mysql`, `sql_support_postgres`, `sql_support_aurora_dsql`), keeping test dependencies (`mockito-core`) isolated in `sql_support_testing`.

---

## 2. Architectural Design Patterns & Principles ##

* **Primary Architecture:** Multi-project modular separation of **Specifications** (`sql_support_specifications`) from **Vendor Driver Implementations** (`sql_support_mysql`, `sql_support_postgres`, `sql_support_aurora_dsql`) and **Test Doubles** (`sql_support_testing`).
* **Design Pattern Implementation Matrix:**

| Design Pattern | Implementation Location | Rationale & Problem Solved |
| :--- | :--- | :--- |
| **Fluent Builder** | `SQLEngineBuilder<T>`, `WithPoolEngine<T>`, `MysqlEngine<T>`, `PostgresEngine<T>`, `StatementInformation` | Standardizes query construction (`isPrepared`, `queryString`, `addParamAtPosition`) across pooled and non-pooled engines. |
| **Abstract Factory / Strategy** | `PooledConnectionCreator`, `MySQLPooledConnectionCreator`, `PostgresPooledConnectionCreator`, `AuroraPostgresPooledConnectionCreator` | Decouples `ConnectionPool` lifecycle management from vendor-specific JDBC driver loading and SSL/URL setup. |
| **Functional Callback / Loan** | `ProducerByCall<P>`, `PoolConnectionBorrower`, `SQLQuery`, `QueryConsumer` | Ensures `Connection`, `Statement`, and `ResultSet` resources are borrowed and closed deterministically around user mapping logic. |
| **Object Pool** | `ConnectionPool` (`LinkedBlockingDeque<PooledConnection>`) | Reuses open JDBC connections with pre-borrow `isUsable()` validation and automatic regeneration on failure. |

---

## 3. Directory & Repository Structure ##

```text
atepoztli-sql_support/
├── settings.gradle                     # Declares rootProject 'sql_support' and 5 subprojects
├── publish.sh                          # Authenticates AWS CodeArtifact and publishes a subproject
├── gradle/
│   ├── libs.versions.toml              # Version catalog (used by sql_support_testing)
│   └── wrapper/                        # Gradle 8.12.1 wrapper
├── .github/workflows/
│   └── gradle-publish.yml              # GitHub Packages publish workflow on release
├── sql_support_specifications/         # Core contracts, ConnectionPool, WithPoolEngine, StatementInformation
├── sql_support_mysql/                  # MySQL Connector/J 9.3.0 pooled & non-pooled implementations
├── sql_support_postgres/               # PostgreSQL 42.7.5 pooled, non-pooled & PostgresSelectQueryFormatter
├── sql_support_aurora_dsql/            # AWS Aurora DSQL SSL connector & pooled connection
├── sql_support_testing/                # ConnectionPoolMock (Mockito-backed test double)
└── docs/artifacts/
    ├── anchor/                         # ADRs and Component descriptors synchronized with code
    ├── backward/                       # Legacy v1.x-v3.0.3-BETA documentation
    ├── public/                         # External contracts, developer guide, and usage guide
    └── templates/                      # Read-only artifact templates and guides
```

---

## 4. Exposed Interfaces & API Contracts ##

* **Public Library Contract:** Documented in [CONTRACT-000001](../contracts/CONTRACT-000001-sql-support-public-api.md).
* **Core Entry Points:**
  * `SQLEngineBuilder<T>` (`WithPoolEngine<T>`, `MysqlEngine<T>`, `PostgresEngine<T>`)
  * `ConnectionPool` (`boot()`, `provide(PoolConnectionBorrower)`, `giveBack(PooledConnection)`, `availableConnections()`)
  * `PooledConnection` / `PooledConnectionCreator`
  * `SQLSelectQueryFormatter` (`PostgresSelectQueryFormatter`)
* **Artifact Distribution:**
  * Published per subproject to AWS CodeArtifact (`org.makechtec.software:*`) via `./publish.sh <subproject_name>`.

---

## 5. Risk-Based Decision Matrix & Deep Uncertainty Mitigation ##

| Identified System Risk | Risk Severity | Architectural Mitigation & Fallback Strategy |
| :--- | :---: | :--- |
| **Stale / Idle-Closed DB Connections** | **High** | `ConnectionPool.provide()` runs `connection.isUsable()` (`SELECT 1;`) before lending; stale connections are closed and replaced via `regenerateConnection()`. |
| **Query Execution `SQLException` Corrupting Pool** | **High** | On `SQLException` during `borrowConnection()`, `ConnectionPool` closes the failing connection, regenerates a fresh one, and rethrows the exception. |
| **Aurora DSQL TLS Misconfiguration** | **High** | `AuroraPostgresPooledConnectionCreator` hard-enforces `sslmode=verify-full`, `DefaultJavaSSLFactory`, and `sslNegotiation=direct`. |
| **Lack of Live DB in CI Unit Tests** | **Medium** | `sql_support_testing` provides `ConnectionPoolMock` with configurable `ResultSet` mocks and `exceptionToForce` fault injection. |
| **Unintended `ParamType` Drift Across Executors** | **Medium** | Documented in [ADR-000003](../../anchor/adrs/ADR-000003-fluent-builder-and-functional-callback-execution.md); new `ParamType` values must be added to `CallExecutorWithPool`, `CallExecutor`, `QueryCaller`, and `PostgresCaller`. |

---

## 6. Developer Onboarding & Quickstart ##

1. **Environment Prerequisites:**
   * JDK 17+ (`JAVA_HOME` configured to Java 17)
   * Gradle Wrapper (`./gradlew` included in repo)
   * Optional: Local MySQL / PostgreSQL instance for live integration tests, AWS CLI for CodeArtifact publishing.

2. **Build & Run Unit Tests:**

```bash
# Build all 5 subprojects and run unit tests (live DB tests are skipped by default)
./gradlew clean build test
```

3. **Run Live Database Integration Tests (Optional):**

```bash
# Enable real-connection tests in sql_support_mysql (requires localhost:3306 MySQL 'test' DB)
isRealConnection=true ./gradlew :sql_support_mysql:test
```

4. **Publish a Subproject to AWS CodeArtifact:**

```bash
# Defaults to sql_support_specifications if no argument is passed
./publish.sh sql_support_specifications
./publish.sh sql_support_postgres
```

---

You may use the following guides to enrich the content:

- [markdown-syntax-guide](../../templates/guides/markdown-syntax-guide.md)
- [mermaid-diagramming-guide](../../templates/guides/mermaid-diagramming-guide.md)
