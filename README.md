# Product Catalog

A full-stack product catalog management application built as a modular monolith. The project provides product, category, attribute, and dictionary management, with server-side pagination, filtering, and bulk operations.

The application was developed with a focus on maintainable architecture, clear separation of responsibilities, data consistency, and handling large datasets.

## Repository

[https://github.com/jula82/product-catalog](https://github.com/jula82/product-catalog)

## Tech Stack

### Backend
- Java 21
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- Spring JDBC
- PostgreSQL 17
- Flyway
- Maven
- JUnit 5
- Mockito

### Frontend
- React 19
- TypeScript
- Vite
- React Router

### Infrastructure
- Docker
- Docker Compose
- PostgreSQL Docker image

## Features

### Product Management
- Create, view, update, and manage products.
- Product listing with server-side pagination.
- Search and filtering.
- Product status management.
- EAN validation.
- Product attribute values.
- Product completeness information.
- Bulk product updates.
- Bulk operations across products belonging to different categories, limited to attributes available for all selected products.

### Category Management
- Create and manage product categories.
- Assign attributes to categories.
- Manage category-specific attribute definitions.
- Support for category-based product attributes.

### Attribute and Dictionary Management
- Manage product attributes.
- Support dictionary-based attributes.
- Manage dictionaries and dictionary values.
- Associate attributes with categories.
- Handle effective attributes inherited through category relationships.

### Frontend
- Product listing and detail-related workflows.
- Search, filtering, and pagination.
- Product selection and bulk editing.
- Category management.
- Attribute and dictionary management.
- Reusable components, hooks, services, and TypeScript types.

## Architecture

The application follows a **modular monolith** approach, with modules organized around business capabilities.

The backend uses principles inspired by Domain-Driven Design (DDD) and Clean Architecture. Business logic is separated from API and persistence concerns, while modules maintain clear responsibilities.

Main backend modules:

- **Product** – product management, validation, search, pagination, and bulk operations.
- **Category** – category management and category-attribute relationships.
- **Attribute** – attribute definitions and their configuration.
- **Dictionary** – dictionary and dictionary value management.
- **Shared** – common functionality and cross-cutting concerns.

The frontend is organized into pages, reusable components, hooks, services, and types. API communication is kept separate from presentation logic.

## Project Structure

```text
product-catalog/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/pl/jula/productcatalog/
│   │   │   │   ├── product/
│   │   │   │   ├── category/
│   │   │   │   ├── attribute/
│   │   │   │   ├── dictionary/
│   │   │   │   └── shared/
│   │   │   └── resources/
│   │   │       └── db/migration/
│   │   └── test/
│   ├── scripts/
│   │   └── benchmark_seed.sql
│   ├── Dockerfile
│   ├── mvnw
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   ├── package.json
│   └── vite.config.ts
├── compose.yaml
├── .gitignore
└── README.md
```

## Running the Application

### Requirements

Make sure the following tools are installed:

- Java 21
- Node.js and npm
- Docker
- Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/jula82/product-catalog.git
cd product-catalog
```

### 2. Start the backend and database

The project uses Docker Compose to start:

- PostgreSQL database.
- Spring Boot backend.
- Database demo-data seeder.

Run:

```bash
docker compose up -d --build
```

Check container status:

```bash
docker compose ps -a
```

The backend starts after PostgreSQL becomes healthy. Flyway applies database migrations during application startup.

Once the backend passes its health check, the seed service executes the demo SQL script.

### 3. Check database seeding

Follow the seeder logs:

```bash
docker compose logs -f db-seed
```

The demo dataset includes:

| Entity | Approximate number of records |
|---|---:|
| Categories | 500 |
| Dictionaries | 10 |
| Dictionary values | 50,000 |
| Attributes | 300 |
| Category-attribute assignments | 300 |
| Products | 200,000 |
| Product attribute values | 4,000,000 |

Verify the number of products:

```bash
docker exec product-catalog-db \
  psql -U product_catalog -d product_catalog \
  -c "SELECT COUNT(*) FROM products;"
```

The seed script is located at:

```text
backend/scripts/benchmark_seed.sql
```

It checks that the target tables are empty before inserting demo data and validates the resulting dataset.

### 4. Start the frontend

The frontend runs separately from Docker Compose.

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the application in your browser at:

```text
http://localhost:5173
```

### Application URLs

| Service | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| Backend health | http://localhost:8080/actuator/health |
| PostgreSQL | localhost:5433 |

## Database Configuration

Docker Compose uses PostgreSQL 17 Alpine.

Default local configuration:

| Setting | Value |
|---|---|
| Database | `product_catalog` |
| Username | `product_catalog` |
| Password | `local_dev_password` |
| Host port | `5433` |
| Container port | `5432` |

The database password can be overridden using the `DB_PASSWORD` environment variable.

For example, create a `.env` file in the project root:

```env
DB_PASSWORD=your_local_password
```

The same password is used by the PostgreSQL and backend services.

### Data Persistence

PostgreSQL data is stored in the Docker named volume:

```text
postgres_demo_data
```

Stopping the application does not delete database contents.

Stop containers:

```bash
docker compose down
```

Start the application again:

```bash
docker compose up -d
```

To completely remove the database volume and its contents:

```bash
docker compose down -v
```

**Warning:** The `-v` option permanently deletes the persisted database data. The demo dataset will need to be generated again on the next fresh startup.

## Running the Backend Locally

If you prefer to run the backend outside Docker, first make sure PostgreSQL is available on `localhost:5433` with the expected database credentials.

Then run:

```bash
cd backend
./mvnw spring-boot:run
```

Flyway manages database schema migrations during application startup.

## Tests and Build

### Backend

Run the backend tests:

```bash
cd backend
./mvnw clean verify
```

Compile the backend:

```bash
./mvnw clean compile
```

Build the application:

```bash
./mvnw clean package
```

### Frontend

Install dependencies:

```bash
cd frontend
npm install
```

Run ESLint:

```bash
npm run lint
```

Create a production build:

```bash
npm run build
```

## API

The backend exposes REST endpoints for the main business modules:

- `/api/products`
- `/api/categories`
- `/api/attributes`
- `/api/dictionaries`
- `/api/dictionary-values`

Product operations include server-side pagination, filtering, validation, and bulk updates.

The backend health endpoint is available at:

```text
GET /actuator/health
```

## Architectural Decisions and Trade-offs

### Modular Monolith

A modular monolith was chosen instead of microservices to keep deployment and infrastructure simple while maintaining clear boundaries between business modules.

This approach allows the application to evolve without introducing distributed-system complexity prematurely.

### Relational Data Model

PostgreSQL was selected because the domain contains structured relationships between products, categories, attributes, and dictionary values.

The relational model helps maintain data integrity and supports complex queries.

### Database Migrations

Flyway is responsible for schema versioning and database migrations.

Hibernate schema generation is configured for validation rather than automatic schema updates, keeping database changes explicit and version-controlled.

### Server-side Pagination and Filtering

Pagination and filtering are performed on the backend rather than loading the entire dataset into the browser.

This is particularly important when working with large product catalogs.

### Bulk Update Logic

Bulk editing needs to account for products belonging to different categories.

The backend determines which attributes are available across all selected products and only allows updates to attributes common to the entire selection.

This keeps the business rules on the backend and prevents invalid updates.

### Separate Demo Data Seeding

The demo dataset is generated using a dedicated SQL script instead of application startup logic.

This keeps benchmark data generation separate from normal application responsibilities and makes it easier to work with larger datasets.

## Simplifications and Future Improvements

The project focuses on the core catalog-management domain and its main workflows.

Possible future improvements include:

- Authentication and role-based authorization.
- More integration and end-to-end tests.
- Frontend component and interaction tests.
- Performance profiling and query optimization against larger datasets.
- Additional database indexes based on measured query patterns.
- Background processing for long-running operations.
- Production deployment configuration.
- More extensive monitoring and observability.
- Accessibility improvements across the frontend.

These are potential extensions rather than features currently claimed as implemented.

## Working with AI During Development

AI tools were used as development support throughout the project.

They helped with:
- Exploring architectural approaches and implementation alternatives.
- Investigating errors and debugging issues.
- Reviewing code structure and identifying potential improvements.
- Discussing edge cases and business rules.
- Preparing and improving project documentation.

AI-generated suggestions were treated as proposals rather than final solutions. Implementation decisions were verified against the actual codebase through compilation, tests, linting, SQL queries, application logs, and manual testing.

The development process remained iterative: implement, run, inspect, identify issues, and refine.

AI was used to support problem-solving and development efficiency, not as a substitute for understanding or validating the implementation.

## License

This project was created as a software development portfolio / technical assignment project.
