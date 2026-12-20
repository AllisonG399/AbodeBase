# ADR-0010: Run MySQL in Docker for tests and local development

- **Status:** Accepted
- **Date:** 2026-12-20
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0005

## 1. Context

The integration tests ran against the same local MySQL database used for development. They log in as the admin, leave test users behind, and the cleanup test hard-deletes every account past its 30-day grace period. Running the tests could therefore damage data the developer cares about, and leftover rows from earlier runs could change test results.

Milestone 2 starts adding content tables, and every later milestone adds tests that create and delete rows. The tests need a database that starts empty and can be thrown away, before there is more data to lose.

The development database itself was a MySQL installed directly on Windows, set up by hand. A new machine or a CI runner would have to repeat that setup.

## 2. Decision Drivers

- Tests can never touch development or hosted data
- Every test run starts from the same empty state
- Tests use the same database engine as production, so migrations and queries behave the same
- Works on the free plans, and later in GitHub Actions
- Little setup on a new machine

## 3. Options Considered

### Option A: Keep sharing the development database

#### Advantages

- Nothing to install or change
- Tests run fastest, with no database to start

#### Disadvantages

- Tests can delete real development data
- Results depend on what earlier runs left behind
- CI would need its own MySQL set up by hand

### Option B: A second database on the installed MySQL

A separate `abodebase_test` schema on the same server, chosen in the test settings.

#### Advantages

- No new tools
- Development data is safe from the tests

#### Disadvantages

- The test schema still keeps rows between runs, so results can still depend on earlier runs
- Each machine needs the schema and a user created by hand
- A mistake in the settings points the tests back at real data with no warning

### Option C: Testcontainers for tests, Docker Compose for development

Tests start a fresh MySQL container for each run and remove it afterwards. Development uses a MySQL container described in a Compose file in the repository.

#### Advantages

- Every test run starts empty and cannot reach any other database
- Same engine and version on every machine, set by a file in the repository
- GitHub Actions runners already have Docker
- Development database can be reset by deleting the container's volume

#### Disadvantages

- Docker Desktop must be installed and running to run the tests
- Each test run takes extra seconds to start the container, and the first run downloads the MySQL image
- Docker Desktop uses memory while it runs

## 4. Decision

Option C.

The test settings in `api/src/test/resources/config/application.yaml` use the Testcontainers JDBC URL `jdbc:tc:mysql:8.0:///abodebase?TC_DAEMON=true`. Spring Boot recognizes it, so no test class changes. Testcontainers' cleanup container removes the database when the run ends, even after a crash.

MySQL 8.0 is used because TiDB, the hosted database (ADR-0005), behaves like it.

Local development moves to a MySQL 8.0 container started with Docker Compose.

Option A was rejected because it can destroy data. Option B was rejected because it keeps state between runs and depends on manual setup on each machine.

## 5. Consequences

### Positive

- Running the tests is always safe
- Test results do not depend on earlier runs
- A new machine needs Docker, the environment variables and nothing else

### Negative / Trade-offs

- Docker Desktop is a requirement for running the tests
- The test run is slower to start
- The API's Docker build still skips tests, because the build has no Docker of its own

### Risks and Mitigations

- **TiDB differs from MySQL 8.0 in places:** the tests can pass on MySQL and a migration still fail on TiDB. Apply new migrations to the trial TiDB database before relying on them.
- **The test settings are moved or overwritten:** the tests would fall back to the database in the `DB_*` variables. Keep the datasource in the test config file, which is merged over the main settings.
- **The admin variables are missing:** `AdminInitializer` creates the admin in each new container from `ABODEBASE_ADMIN_*`, and the tests log in with them. Both fail clearly if they are unset.

## 6. Implementation Notes

- Dependency: `org.testcontainers:testcontainers-mysql`, test scope, version managed by Spring Boot (Testcontainers 2).
- `TC_DAEMON=true` keeps the container alive until the test run ends, so test classes with their own Spring context share it.
- The Compose file and its settings are added in `chore/test-database`. Its credentials stay out of git.
- GitHub Actions (`chore/dev-tooling`) can run the tests with the same settings.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0005
- External technical references: [Testcontainers JDBC support](https://java.testcontainers.org/modules/databases/jdbc/), [Docker Compose](https://docs.docker.com/compose/)
