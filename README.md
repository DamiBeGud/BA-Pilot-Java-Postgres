# Batch labels

Source-only DeployFlow pilot for Java, migration and a PostgreSQL-backed authenticated route. This program is outside the 20 main-study cases.

Use Java 17 or later and Maven. Run `mvn -B test` and `mvn -B package`. Assign an empty PostgreSQL database through `DATABASE_URL` and a bearer token through `API_TOKEN`. Migrate with `java -jar target/ba-pilot-java-postgres-0.1.0.jar migrate` and start with `java -jar target/ba-pilot-java-postgres-0.1.0.jar`. Flyway records the migration version and allows no-op replay.

The default port is 8316 and can be overridden with `PORT`. `GET /health/live` checks the process. `GET /health/ready` checks the migrated table. `POST /labels` accepts a unique reference, a quantity from 1 to 50, and either the north or south lane. `GET /labels/{reference}` reads it back. Both business routes require bearer authentication.
