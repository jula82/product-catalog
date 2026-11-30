# Product Catalog

A fullstack product catalog application built as a modular monolith.

## Tech Stack

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- Spring JDBC
- PostgreSQL
- Flyway

### Frontend
- React
- TypeScript
- Vite

## Architecture

The application follows pragmatic Domain-Driven Design (DDD) principles
and Clean Architecture within a modular monolith.

## Project Structure

- `backend/` – Java and Spring Boot application
- `frontend/` – React and TypeScript application
- `docs/` – architecture decisions and documentation

## Running the Application

Instructions will be added as the application is implemented.

## Tests

Instructions will be added as the test suites are implemented.
# Product Catalog

A product catalog management system built as a modular monolith using Java 21 and Spring Boot 4.

The backend follows pragmatic Domain-Driven Design (DDD) and Clean Architecture principles, with clear separation between domain, application, API, and infrastructure layers.

## Tech Stack

- Java 21
- Spring Boot 4.2
- Spring Data JPA
- PostgreSQL 17
- Flyway
- Maven
- JUnit 5
- Mockito
- Spring MVC Test

## Architecture

The backend is organized into business modules:

- **Product** – product lifecycle, EAN validation, product attributes and activation rules.
- **Category** – category hierarchy and attribute assignment.
- **Attribute** – attribute definitions and supported value types.
- **Dictionary** – dictionaries and normalized dictionary values.
- **Shared** – common API exception handling and domain exceptions.

Each module separates its responsibilities into:

- `domain/` – domain models and business rules.
- `application/` – use cases and application services.
- `api/` – REST controllers, DTOs and API mappers.
- `infrastructure/` – persistence adapters, JPA entities, repositories and mappers.

## Implemented Features

- Category creation and attribute assignment.
- Attribute definitions with TEXT, NUMBER, BOOLEAN and DICTIONARY types.
- Dictionary creation and dictionary value management.
- Product creation and retrieval by ID or EAN.
- Product name and category updates.
- Product attribute value management.
- Product activation with required-attribute validation.
- EAN-8 and EAN-13 validation, including checksum verification.
- REST API validation and centralized exception handling.
- Database schema versioning with Flyway migrations.

## Database

PostgreSQL 17 is used as the persistence layer.

The database schema is managed by Flyway migrations.

Hibernate schema validation is enabled using `ddl-auto=validate`.

## Running Locally

### Prerequisites

- Java 21
- Docker and Docker Compose
- Maven (or use the included Maven Wrapper)

### 1. Start PostgreSQL

From the project root:

```bash
docker compose up -d
```

PostgreSQL is exposed on port `5433`.

Default local development configuration:

- Database: `product_catalog`
- Username: `product_catalog`
- Password: `local_dev_password`

The database password can be overridden using the `DB_PASSWORD` environment variable in Docker Compose. Keep development credentials out of production environments.

### 2. Run the backend

From the project root:

```bash
cd backend
./mvnw spring-boot:run
```

The API is available at:

`http://localhost:8080`

Flyway migrations are applied automatically on application startup.

## Running Tests

From the `backend/` directory:

```bash
./mvnw clean verify
```

The test suite includes:

- Domain unit tests.
- Application service tests.
- REST controller tests using MockMvc.
- Persistence adapter integration tests.
- Full application integration tests using PostgreSQL.

## Main API Endpoints

| Resource | Endpoint |
|---|---|
| Categories | `/api/categories` |
| Attributes | `/api/attributes` |
| Dictionaries | `/api/dictionaries` |
| Products | `/api/products` |
| Product by EAN | `/api/products/ean/{ean}` |

## Project Structure

```text
product-catalog/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
├── compose.yaml
├── .gitignore
└── README.md
```
