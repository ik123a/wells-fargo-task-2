# Counselor data model · Wells Fargo Forage Task 2

A Spring Boot exercise modeling advisors, clients, portfolios, and security holdings with JPA. It has no customer-facing UI, REST endpoints, or authentication. Use synthetic exercise data only.

## Build and verify

Use JDK 17 or later and the checked-in Maven wrapper. Maven Central is required for the initial dependency download.

```sh
sh ./mvnw verify
```

On Windows, run `mvnw.cmd verify`. The integration test boots the application against a named in-memory H2 database, persists all four synthetic entities, clears the persistence context, and reloads their foreign-key relationships. No database server or credentials are required.

## Data model

```mermaid
erDiagram
    Advisor ||--o{ Client : advises
    Client ||--o{ Portfolio : holds
    Portfolio ||--o{ Security : contains
```

Each entity has a generated ID. The child entity owns each foreign key; the implementation does not maintain inverse collections. Spring Boot 3.0.4 is retained for the original exercise, not presented as a production deployment baseline.
