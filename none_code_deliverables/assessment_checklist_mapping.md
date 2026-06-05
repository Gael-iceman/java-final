# Assessment Checklist Mapping

## Analysis
- Database schema, constraints, and relationships: Implemented via JPA entities.
- Database routines identified and scripted: `src/main/resources/schema.sql`.
- Database normalization and architecture flow: provided in deliverables docs and SVG diagrams.
- Models, repositories, services, and security: fully implemented.

## Preliminary Setup
- JDK 21 used.
- Spring Boot configured with Maven dependencies.
- Application properties configured for MySQL + SMTP + JWT + Swagger.
- Hibernate integrated through Spring Data JPA.
- Security configured using JWT and RBAC.

## Product Implementation and Exhibition
- OOP applied using:
  - encapsulated model classes
  - interface-based repositories
  - dependency injection
  - service abstraction and transaction handling
- Controllers provide endpoint generation and API testing through Swagger.
- Validation annotations enforce input constraints.
- Billing, payments, and notifications implemented end-to-end.
- Passwords encrypted using BCrypt.
- SQL DDL, trigger, procedure, cursor, and view included.
- Current limitation: `TIER_BASED` exists as a tariff label, but the active bill formula uses the flat `unitPrice`; present the implementation as flat tariff billing unless tier slabs are added.

## Closing Activities (manual exam step)
- Export project zip and DB backup.
- Remove/rotate sensitive credentials before final submission.
- Submit both soft and printed documentation.
