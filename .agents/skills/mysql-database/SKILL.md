---
name: mysql-database
description: Designs, configures, and queries MySQL databases, including schemas, relationships, indexes, migrations, and Spring Boot connections. Use when implementing or troubleshooting Chnowa Fama?'s MySQL persistence.
---

# MySQL Database

## Purpose
Help design a reliable MySQL data model for Chnowa Fama? and explain how the application stores and retrieves its data.

## Before Working
1. Inspect the existing database configuration, schema, migration tool, Spring Data setup, and MySQL version if available.
2. Follow existing project conventions. Do not replace the migration tool or database approach without explaining the reason and asking first.
3. Confirm whether the user wants schema design, a query, configuration, implementation, or troubleshooting.

## Data Modeling
- Use appropriate primary keys, foreign keys, `NOT NULL` constraints, and unique constraints.
- Model the core relationships explicitly. An `Application` should reference one `Event` and one student; an `Event` should reference its owning organization.
- Choose column types appropriate to the data, such as `DATE` or `DATETIME` for dates and bounded `VARCHAR` values for short text.
- Consider indexes for frequently filtered or joined columns, but avoid adding indexes without a likely query use.
- Prevent duplicate applications for the same student and event with an appropriate database constraint when consistent with the application rules.
- Use clear, consistent table and column names that match the existing project.

## Schema Changes and Spring Boot
- Use the project's existing migration system, such as Flyway or Liquibase, when present.
- Do not silently drop, rename, or destructively change columns or tables. Explain the impact and provide a safe migration approach.
- Keep database credentials in environment configuration, not committed source files.
- Use placeholders in `.env.example`; never include real credentials.
- Configure Spring Boot to use the project's actual MySQL settings. Do not assume that `localhost` inside a container means the MySQL service.
- Do not rely on automatic schema creation as a substitute for versioned migrations in a shared or deployed environment.

## Queries and Troubleshooting
- Prefer parameterized queries and the project's existing Spring Data approach.
- Explain joins, constraints, and query behavior in beginner-friendly terms.
- When troubleshooting, inspect the exact error, connection settings, schema, and relevant entity mappings before suggesting changes.
- Avoid exposing passwords or other secrets in logs or examples.

## Verification
When possible, verify migrations, application startup, or the relevant tests against the configured database. Report what was actually checked and do not claim a database change succeeded unless verified.