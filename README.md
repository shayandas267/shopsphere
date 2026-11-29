# ShopSphere

ShopSphere is a full-stack e-commerce application currently under development. The backend is being built using Spring Boot, Java 21, and PostgreSQL, following a layered architecture and REST API principles.

## Tech Stack

- **Language:** Java 21
- **Backend:** Spring Boot 4.2.0
- **Build Tool:** Maven
- **Database:** PostgreSQL 17
- **ORM:** Spring Data JPA / Hibernate
- **Validation:** Jakarta Bean Validation
- **Containerization:** Docker
- **API Testing:** Postman

## Project Architecture

ShopSphere follows a layered architecture:

```text
Client
  |
  v
Controller Layer
  |
  v
Service Layer
  |
  v
Repository Layer
  |
  v
PostgreSQL Database
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Contains business logic and transaction management |
| Repository | Handles database operations |
| Entity | Represents database tables |
| DTO | Defines API request and response structures |
| Exception | Handles application-specific exceptions |
| Global Exception Handler | Provides centralized API error handling |

## Project Structure

```text
src/main/java/com/shopsphere/
│
├── ShopsphereApplication.java
│
├── category/
│   ├── Category.java
│   ├── CategoryRepository.java
│   ├── CategoryService.java
│   ├── CategoryController.java
│   │
│   └── dto/
│       ├── CategoryRequest.java
│       └── CategoryResponse.java
│
└── common/
    ├── dto/
    │   └── ApiErrorResponse.java
    │
    └── exception/
        ├── ResourceNotFoundException.java
        ├── DuplicateResourceException.java
        └── GlobalExceptionHandler.java
```

## Database Configuration

ShopSphere uses PostgreSQL running inside Docker.

| Configuration | Value |
|---|---|
| Database | shopsphere |
| Username | shopsphere_user |
| Password | shopsphere_pass |
| Host | localhost |
| Port | 5432 |

**Note:** These are local development credentials. Do not use them in production. Keep real credentials outside version control.

### Docker PostgreSQL Setup

```bash
docker run --name shopsphere-postgres \
  -e POSTGRES_DB=shopsphere \
  -e POSTGRES_USER=shopsphere_user \
  -e POSTGRES_PASSWORD=shopsphere_pass \
  -p 5432:5432 \
  -v shopsphere-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

### Application Configuration

The database connection is configured in `src/main/resources/application.properties`.

```properties
spring.application.name=shopsphere

# PostgreSQL Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/shopsphere
spring.datasource.username=shopsphere_user
spring.datasource.password=shopsphere_pass
spring.datasource.driver-class-name=org.postgresql.Driver

# Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Server Configuration
server.port=8080
```

## Running the Application

### Prerequisites

- Java 21
- Docker Desktop
- PostgreSQL Docker container

### Start PostgreSQL

```bash
open -a Docker
docker start shopsphere-postgres
```

### Start Spring Boot

Navigate to the project directory:

```bash
cd ~/Developer/shopsphere/shopsphere
```

Run the application:

```bash
./mvnw spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### Stop the Application

Stop Spring Boot using `Ctrl + C`.

Stop PostgreSQL:

```bash
docker stop shopsphere-postgres
```

## Implemented Module: Category Management

The Category module provides complete CRUD functionality.

### Category Entity

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key |
| name | String | Required, unique, maximum 100 characters |
| description | String | Optional, maximum 500 characters |
| createdAt | LocalDateTime | Creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

### REST API Endpoints

Base URL: `/api/categories`

| Method | Endpoint | Description | HTTP Status |
|---|---|---|---|
| GET | `/api/categories` | Retrieve all categories | 200 |
| GET | `/api/categories/{id}` | Retrieve category by ID | 200 |
| POST | `/api/categories` | Create category | 201 |
| PUT | `/api/categories/{id}` | Update category | 200 |
| DELETE | `/api/categories/{id}` | Delete category | 204 |

### Example Category Request

```json
{
  "name": "Electronics & Gadgets",
  "description": "Electronic devices, gadgets and accessories"
}
```

### Example Category Response

```json
{
  "id": 1,
  "name": "Electronics & Gadgets",
  "description": "Electronic devices, gadgets and accessories",
  "createdAt": "2026-11-29T14:20:31.687315",
  "updatedAt": "2026-11-29T14:24:12.812138"
}
```

## Validation and Exception Handling

ShopSphere implements centralized exception handling using Spring's `@RestControllerAdvice`.

### Validation Rules

- Category name cannot be blank.
- Category name cannot exceed 100 characters.
- Category description cannot exceed 500 characters.

### Custom Exceptions

| Exception | HTTP Status | Purpose |
|---|---|---|
| ResourceNotFoundException | 404 | Requested resource does not exist |
| DuplicateResourceException | 409 | Duplicate resource detected |
| MethodArgumentNotValidException | 400 | Request validation failed |

### Standard Error Response

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Category not found with ID: 99999",
  "path": "/api/categories/99999",
  "timestamp": "2026-11-29T14:56:11.062172"
}
```

## Transaction Management

Transaction management is implemented in the service layer using Spring's `@Transactional`.

- Read operations use `@Transactional(readOnly = true)`.
- Create, update, and delete operations use read-write transactions.
- Database operations benefit from transaction boundaries and rollback behavior.

## Testing

Run the Maven test lifecycle:

```bash
./mvnw clean test
```

API testing is performed using Postman.

Verified scenarios include:

- Category creation and retrieval
- Category updates and deletion
- Empty category name validation
- Category not found handling
- Duplicate category creation
- Duplicate category name during updates
- Correct HTTP response codes

## Development Progress

- [x] Development environment setup on macOS
- [x] Java 21 and Maven configuration
- [x] Docker and PostgreSQL setup
- [x] Spring Boot project initialization
- [x] Database connectivity
- [x] Category entity and repository
- [x] Category service and controller
- [x] Category CRUD APIs
- [x] Request and response DTOs
- [x] Request validation
- [x] Custom exception classes
- [x] Global exception handling
- [x] REST-compliant HTTP status codes
- [x] Duplicate validation for create and update
- [x] Transaction management
- [x] Postman API testing

## Upcoming Development

- [ ] Product Management module
- [ ] Product and Category relationship
- [ ] Product CRUD APIs
- [ ] User Management
- [ ] Authentication and Authorization
- [ ] Shopping Cart
- [ ] Order Management
- [ ] Payment Integration
- [ ] React frontend
- [ ] React Native mobile application

---

**ShopSphere** — Building a scalable e-commerce platform with Spring Boot and modern web technologies.