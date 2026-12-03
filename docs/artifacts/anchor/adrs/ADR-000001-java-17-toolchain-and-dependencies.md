# ADR-000001: Java 17 Toolchain and Minimal Dependency Footprint #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

`atepoztli-sql_support` is a lightweight JDBC utility library intended to be embedded in backend Java services without imposing heavy framework dependencies (such as Spring JDBC or JPA/Hibernate). Across all subprojects (`sql_support_specifications`, `sql_support_mysql`, `sql_support_postgres`, `sql_support_aurora_dsql`, and `sql_support_testing`), the library needs modern Java language features (records, switch expressions, `var`, `Optional`) while keeping transitive dependencies minimal and predictable.

## Decision ##

Standardize all five Gradle subprojects on the **Java 17** toolchain (`JavaLanguageVersion.of(17)`) with a minimal, explicit dependency set:

| Dependency | Scope | Version | Purpose |
| :--- | :---: | :---: | :--- |
| `org.apache.commons:commons-math3` | `api` | `3.6.1` | Exported utility dependency across modules |
| `com.google.guava:guava` | `implementation` | `33.4.8-jre` / `33.3.1-jre` | Internal utilities (e.g., `TypeToken` import in `PostgresCaller`) |
| `io.freefair.lombok` | Gradle plugin | `8.6` | Boilerplate reduction (`@Getter`, `@Log` in `SQLSupport`) in non-testing modules |
| `org.junit.jupiter:junit-jupiter` | `testImplementation` | `5.11.4` / `5.11.1` | Unit and integration test execution via JUnit Platform |
| `org.mockito:mockito-core` | `testImplementation` / `implementation` (`sql_support_testing`) | `5.17.0` | Mocking JDBC objects in tests and `ConnectionPoolMock` |

## Consequences ##

* **Positive:**
  * Java 17 records (`ConnectionInformation`, `QueryParam`, `WhereClause`, `MySQLPooledConnection`, `PostgresPooledConnection`, `AuroraPostgresPooledConnection`) eliminate boilerplate for immutable value types.
  * Switch expressions simplify `ParamType` binding in `CallExecutor`, `CallExecutorWithPool`, `QueryCaller`, and `PostgresCaller`.
  * Consumers do not inherit Spring or reflection-heavy ORM transitive trees.
* **Negative / Risks:**
  * Consumers must run on JDK 17 or higher.
  * `sql_support_testing` uses `gradle/libs.versions.toml` (`build.gradle.kts`) while the other four modules use Groovy `build.gradle` with inline versions, creating minor version-alignment drift (`guava` `33.3.1-jre` vs. `33.4.8-jre`, `junit-jupiter` `5.11.1` vs. `5.11.4`).
