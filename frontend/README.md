# Product Catalog

A fullstack product catalog management application built as a **modular monolith** using Java 21, Spring Boot, React and TypeScript.

The backend follows pragmatic Domain-Driven Design (DDD) and Clean Architecture principles, with business modules separated into domain, application, API and infrastructure layers.

## Tech Stack

### Backend
- Java 21
- Spring Boot 4
- Spring Data JPA
- Spring JDBC
- PostgreSQL 17
- Flyway
- Maven
- JUnit 5
- Mockito
- Spring MVC Test

### Frontend
- React 19
- TypeScript 6
- Vite 8
- React Router 7

## Architecture

The backend is organized as a modular monolith with the following business modules:

- **Product** – product lifecycle, EAN validation, attribute values and activation rules.
- **Category** – category management and attribute assignment.
- **Attribute** – attribute definitions, types and validation rules.
- **Dictionary** – dictionaries and normalized dictionary values.
- **Shared** – common exceptions and API error handling.

Each module separates responsibilities into:

- `domain/` – domain models and business rules.
- `application/` – application services and use cases.
- `api/` – REST controllers, request/response DTOs and mappers.
- `infrastructure/` – persistence adapters, JPA entities and repositories.

## Features

### Product Management
- Create and retrieve products.
- Retrieve products by ID or EAN.
- Rename products.
- Change product categories.
- Update product attribute values.
- Activate draft products.
- Delete products.
- Track product modification timestamps.

### Categories and Attributes
- Create categories.
- Assign attributes to categories.
- Define attributes with the following types:
  - TEXT
  - NUMBER
  - BOOLEAN
  - DICTIONARY
- Support required and optional attributes.
- Support single-value and multi-value attributes.

### Dictionaries
- Create dictionaries.
- Add dictionary values.
- Use dictionary values as product attribute values.

### Validation and Business Rules
- EAN-8 and EAN-13 validation, including checksum verification.
- Required attribute validation during product activation.
- Attribute type validation.
- Dictionary value validation.
- Multi-value attribute constraints.
- Centralized REST API exception handling.

## Project Structure

```text
product-catalog/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
├── frontend/
│   ├── src/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── types/
│   │   └── ...
│   ├── package.json
│   └── vite.config.ts
├── docs/
├── compose.yaml
├── .gitignore
└── README.md
```

## Prerequisites

Make sure the following tools are installed:

- Java 21
- Docker and Docker Compose
- Node.js 22+
- npm

## Running Locally

### 1. Start PostgreSQL

From the project root, run:

```bash
docker compose up -d
```

PostgreSQL 17 will be available on port `5433`.

Default local development configuration:

| Setting | Value |
|---|---|
| Database | `product_catalog` |
| Username | `product_catalog` |
| Password | `local_dev_password` |
| Host port | `5433` |

The database password can be overridden using the `DB_PASSWORD` environment variable.

### 2. Run the Backend

From the project root:

```bash
cd backend
./mvnw spring-boot:run
```

The backend API will be available at:

`http://localhost:8080`

Flyway migrations are applied automatically during application startup.

### 3. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at:

`http://localhost:5173`

Vite is configured to proxy `/api` requests to the backend at `http://localhost:8080`.

## Running Tests and Checks

### Backend tests

From the `backend/` directory:

```bash
./mvnw clean test
```

### Frontend production build

From the `frontend/` directory:

```bash
npm run build
```

### Frontend linting

```bash
npm run lint
```

## Main API Endpoints

All API endpoints are exposed under the `/api` prefix.

| Resource | Endpoint |
|---|---|
| Products | `/api/products` |
| Product by ID | `/api/products/{id}` |
| Product by EAN | `/api/products/ean/{ean}` |
| Product name | `/api/products/{id}/name` |
| Product attributes | `/api/products/{id}/attributes` |
| Product category | `/api/products/{id}/category` |
| Product activation | `/api/products/{id}/activate` |
| Categories | `/api/categories` |
| Attributes | `/api/attributes` |
| Dictionaries | `/api/dictionaries` |

## Database

PostgreSQL 17 is used as the persistence layer.

Database schema changes are managed using Flyway migrations. Hibernate schema validation is enabled with:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

The application uses environment variables for database configuration:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/product_catalog` |
| `DB_USERNAME` | `product_catalog` |
| `DB_PASSWORD` | `local_dev_password` |

## Design Goals

The project focuses on:

- Clear separation of business logic and infrastructure.
- Explicit domain models and business rules.
- Modular architecture without unnecessary microservice complexity.
- Type-safe API contracts.
- Data integrity and validation.
- Maintainable and testable code.
