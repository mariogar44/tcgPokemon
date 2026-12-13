# Architecture
Spring Boot 3 / Java 21 exposes validated DTO REST endpoints. PostgreSQL schema is managed by Flyway. Configure `JWT_SECRET` (32+ bytes), `FRONTEND_ORIGIN`, and `TCG_COLLECTORS_API_KEY` through environment variables. The mock adapter safely returns an unconfigured fallback until the provider contract is configured. Angular uses standalone components and in-memory auth state.
