# ADR-000006: AWS CodeArtifact and GitHub Packages Publishing Strategy #

* **Created At:** 2026-12-03
* **Last Updated:** 2026-12-03
* **Author(s):** Architecture / Documentation Sync

----

## Context ##

With five independent Gradle subprojects under `org.makechtec.software`, each artifact (`sql_support_specifications`, `sql_support_mysql`, `sql_support_postgres`, `sql_support_aurora_dsql`, `sql_support_testing`) has its own release cadence and version number. The organization hosts internal Maven artifacts in AWS CodeArtifact (`makech-technology-maven-repository` in `us-east-2`).

## Decision ##

Configure `maven-publish` in every subproject's `build.gradle` / `build.gradle.kts` targeting AWS CodeArtifact, and provide `publish.sh` at the repository root to authenticate via AWS CLI (`aws codeartifact get-authorization-token`) and run `./gradlew -p <subproject> clean build publish`:

| Subproject | Group ID | Artifact ID | Current Version |
| :--- | :--- | :--- | :---: |
| `sql_support_specifications` | `org.makechtec.software` | `sql_support_specifications` | `3.0.9-BETA` |
| `sql_support_mysql` | `org.makechtec.software` | `sql_support_mysql` | `1.0.0-RELEASE` |
| `sql_support_postgres` | `org.makechtec.software` | `sql_support_postgres` | `1.0.2-RELEASE` |
| `sql_support_aurora_dsql` | `org.makechtec.software` | `sql_support_aurora_dsql` | `1.0.2-RELEASE` |
| `sql_support_testing` | `org.makechtec.software` | `sql_support_testing` | `1.0.3-BETA` |

Additionally, `.github/workflows/gradle-publish.yml` remains configured to run `build` and `publish` on GitHub `release: [created]` events using JDK 17 Temurin.

## Consequences ##

* **Positive:**
  * Subprojects can be built, tested, and published independently without bumping unrelated modules.
  * `publish.sh` standardizes CodeArtifact token retrieval and clean build verification before upload.
* **Negative / Risks:**
  * Publishing requires AWS CLI credentials with CodeArtifact permissions for domain `makech-technology` (`879381274336`, `us-east-2`).
  * Because `sql_support_mysql`, `sql_support_postgres`, `sql_support_aurora_dsql`, and `sql_support_testing` use `implementation(project(':sql_support_specifications'))`, consumers resolving from CodeArtifact must ensure the matching `sql_support_specifications` version is available.
