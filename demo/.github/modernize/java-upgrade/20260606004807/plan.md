# Upgrade Plan: demo (20260606004807)

- **Generated**: 2026-06-06 00:48:07
- **HEAD Branch**: N/A
- **HEAD Commit ID**: N/A

## Available Tools

**JDKs**
- JDK 21.0.11: C:\Program Files\Java\jdk-21.0.11\bin (current project JDK, used by steps 1-5)

**Build Tools**
- Maven Wrapper: 3.9.16 (available, no upgrade required)

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: N/A (git unavailable)
- Run tests before and after the upgrade: true

## Upgrade Goals

- Use PostgreSQL JDBC driver at runtime
- Keep Spring Boot 4.0.6
- Keep Java 21

## Technology Stack

| Technology/Dependency | Current | Min Compatible | Why Incompatible |
| --------------------- | ------- | -------------- | ---------------- |
| Java | 21 | 21 | User-selected current stack |
| Spring Boot | 4.0.6 | 4.0.6 | Current stack is already modern |
| Maven Wrapper | 3.9.16 | 3.9.0 | Compatible with Java 21 and Spring Boot 4 |
| PostgreSQL JDBC Driver | managed by Spring Boot 4.0.6 | 42.x | Required for PostgreSQL runtime connectivity |
| H2 Database | 2.x | test scope only | Must be scoped to tests to avoid production runtime conflict |
| springdoc-openapi-starter-webmvc-ui | 2.1.0 | 2.1.0 | Compatible with current Spring Boot selection |

## Derived Upgrades

- No major Spring Boot or JDK version upgrade is required; the project is already on Spring Boot 4.0.6 and Java 21.
- Change runtime datasource configuration from H2 to PostgreSQL.
- Retain H2 in test scope only so `DemoApplicationTests` can continue loading the Spring context without requiring a live PostgreSQL instance.
- Make datasource configuration environment-friendly by using placeholder values for production connection details.

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|-----------|---------|--------|--------|--------|
| pom.xml | com.h2database:h2 | runtime | upgrade scope | test | Preserve in-memory DB for tests only while switching production runtime to PostgreSQL |
| pom.xml | org.postgresql:postgresql | runtime | keep/manage | runtime | Provide PostgreSQL driver at runtime for production use |
| pom.xml | org.apache.maven.plugins:maven-compiler-plugin | unspecified version | add/version pin | 3.11.0 | Explicit plugin version for Java 21 compatibility and stable compile behavior |

### Source Code Changes

| File | Location | Current | Required Change | Reason |
|------|----------|---------|----------------|--------|
| (no Java source changes) | N/A | N/A | N/A | No code-level API changes are required for PostgreSQL driver use |

### Configuration Changes

| File | Property/Setting | Current | Required Change | Reason |
|------|------------------|---------|----------------|--------|
| src/main/resources/application.properties | spring.datasource.url | empty | Set to `jdbc:postgresql://localhost:5432/demo` or environment placeholder | Use PostgreSQL runtime datasource |
| src/main/resources/application.properties | spring.datasource.driverClassName | org.h2.Driver | org.postgresql.Driver | Switch runtime JDBC driver to PostgreSQL |
| src/main/resources/application.properties | spring.datasource.username | sa | postgres | Match PostgreSQL defaults; allow override via environment variables |
| src/main/resources/application.properties | spring.datasource.password | empty | set placeholder or environment variable | Configure PostgreSQL credentials at runtime |
| src/main/resources/application.properties | spring.jpa.properties.hibernate.dialect | missing | add `org.hibernate.dialect.PostgreSQLDialect` | Ensure Hibernate uses the correct SQL dialect for PostgreSQL |
| src/main/resources/application.properties | spring.h2.console.enabled | true | remove | H2 console is not needed for PostgreSQL runtime |
| src/test/resources/application.properties | test datasource settings | none | add H2 in-memory configuration | Keep tests isolated and runnable without a local PostgreSQL instance |

### CI/CD Changes

| File | Location | Current | Required Change |
|------|----------|---------|----------------|
| none | N/A | N/A | N/A |

### Risks & Warnings

- **Local runtime dependency**: moving production config to PostgreSQL means the application will require a PostgreSQL instance to start with default settings. Mitigation: use environment variables and keep tests on H2.
- **Test coverage risk**: changing `application.properties` affects Spring context loading. Mitigation: add dedicated `src/test/resources/application.properties` with H2 settings so tests continue to pass.
- **No version control**: changes are not tracked with git in this workspace. Mitigation: all upgrade artifacts are recorded in `.github/modernize/java-upgrade/20260606004807`.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: Confirm the available JDK and use the Maven wrapper that matches the project.
  - **Changes to Make**: None; verify environment and tool availability.
  - **Verification**: `./mvnw -q -v` using JDK 21

- Step 2: Setup Baseline
  - **Rationale**: Capture current build/test health before making configuration changes.
  - **Changes to Make**: None; run baseline build and tests.
  - **Verification**: `./mvnw clean test-compile -q && ./mvnw clean test -q` using JDK 21

- Step 3: Configure PostgreSQL runtime and preserve H2 for tests
  - **Rationale**: Switch production runtime to PostgreSQL while preventing test breakage.
  - **Changes to Make**: Apply dependency scope change for H2, keep Postgres runtime driver, update main application properties, add test resource properties.
  - **Verification**: `./mvnw clean test-compile -q` using JDK 21

- Step 4: CVE Validation & Fix
  - **Rationale**: Ensure direct dependencies do not contain known Java CVEs after configuration changes.
  - **Changes to Make**: Scan direct dependencies and patch any reported CVEs.
  - **Verification**: `./mvnw -q -DskipTests dependency:list -DexcludeTransitive=true` and CVE resolution via tooling

- Step 5: Final Validation
  - **Rationale**: Confirm the upgrade is complete and all tests pass.
  - **Changes to Make**: Resolve any test failures and finalize configuration.
  - **Verification**: `./mvnw clean test -q` using JDK 21
