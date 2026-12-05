# ShopSphere – E-Commerce Backend

ShopSphere is a learning project focused on building a scalable e-commerce backend using Java, Spring Boot, and PostgreSQL.

The project follows a layered architecture and currently implements Category Management and Product Management with RESTful CRUD APIs.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.2.0 | Backend application framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM and entity management |
| PostgreSQL 17 | Relational database |
| Maven | Build and dependency management |
| Docker | PostgreSQL containerization |
| Jakarta Validation | Request validation |
| Postman | API testing |

## Architecture

The application follows a layered architecture:

```text
Client / Postman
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
Hibernate / JPA
       |
       v
PostgreSQL
```

### Layer Responsibilities

- **Controller:** Handles HTTP requests, request validation, and HTTP responses.
- **Service:** Contains business logic and DTO mapping.
- **Repository:** Handles database operations through Spring Data JPA.
- **Entity:** Represents database tables and relationships.
- **DTO:** Controls the data received from and returned to clients.
- **Global Exception Handler:** Handles application exceptions and produces consistent error responses.

## Project Structure

```text
shopsphere/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── shopsphere/
│   │   │           │
│   │   │           ├── ShopsphereApplication.java
│   │   │           │
│   │   │           ├── category/
│   │   │           │   ├── Category.java
│   │   │           │   ├── CategoryRepository.java
│   │   │           │   ├── CategoryService.java
│   │   │           │   ├── CategoryController.java
│   │   │           │   └── dto/
│   │   │           │       ├── CategoryRequest.java
│   │   │           │       └── CategoryResponse.java
│   │   │           │
│   │   │           ├── product/
│   │   │           │   ├── Product.java
│   │   │           │   ├── ProductRepository.java
│   │   │           │   ├── ProductService.java
│   │   │           │   ├── ProductController.java
│   │   │           │   └── dto/
│   │   │           │       ├── ProductRequest.java
│   │   │           │       └── ProductResponse.java
│   │   │           │
│   │   │           └── common/
│   │   │               ├── dto/
│   │   │               │   └── ApiErrorResponse.java
│   │   │               └── exception/
│   │   │                   ├── ResourceNotFoundException.java
│   │   │                   ├── DuplicateResourceException.java
│   │   │                   └── GlobalExceptionHandler.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── .mvn/
├── mvnw
├── pom.xml
└── README.md
```

## Database Configuration

ShopSphere uses PostgreSQL 17 running inside Docker.

### Database Details

| Property | Value |
|---|---|
| Database | shopsphere |
| Username | shopsphere_user |
| Password | shopsphere_pass |
| Host | localhost |
| Port | 5432 |
| Container | shopsphere-postgres |

### PostgreSQL Docker Setup

Run this command only during the initial database setup:

```bash
docker run --name shopsphere-postgres \
  -e POSTGRES_DB=shopsphere \
  -e POSTGRES_USER=shopsphere_user \
  -e POSTGRES_PASSWORD=shopsphere_pass \
  -p 5432:5432 \
  -v shopsphere-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

The named Docker volume preserves database data when the container is stopped or removed.

### application.properties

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

**Note:** These credentials are for local development. Use environment variables and secure secrets management for production.

## Running the Application

### Prerequisites

- Java 21
- Docker Desktop
- Git
- Postman (recommended)

### 1. Start Docker Desktop

```bash
open -a Docker
```

Wait until Docker Desktop has started.

### 2. Start PostgreSQL

```bash
docker start shopsphere-postgres
```

If the container is already running, Docker will report that it is running.

### 3. Navigate to the Project

```bash
cd ~/Developer/shopsphere/shopsphere
```

### 4. Open the Project in VS Code

```bash
code .
```

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

The application will run at:

```text
http://localhost:8080
```

### 6. Stop the Application

Press:

```text
Ctrl + C
```

To stop PostgreSQL:

```bash
docker stop shopsphere-postgres
```

## Implemented Modules

### 1. Category Management

Category Management provides REST APIs to create, retrieve, update, and delete product categories.

**Category Entity Fields**

| Field | Description |
|---|---|
| id | Unique category identifier |
| name | Category name |
| description | Category description |
| createdAt | Creation timestamp |
| updatedAt | Last update timestamp |

**API Endpoints**

| HTTP Method | Endpoint | Description | Status |
|---|---|---|---|
| GET | `/api/categories` | Get all categories | 200 |
| GET | `/api/categories/{id}` | Get category by ID | 200 |
| POST | `/api/categories` | Create category | 201 |
| PUT | `/api/categories/{id}` | Update category | 200 |
| DELETE | `/api/categories/{id}` | Delete category | 204 |

### 2. Product Management

Product Management provides REST APIs to manage products and associate them with existing categories.

**Product Entity Fields**

| Field | Description |
|---|---|
| id | Unique product identifier |
| name | Product name |
| description | Product description |
| price | Product price |
| stockQuantity | Available stock |
| imageUrl | Product image URL |
| category | Associated category |
| createdAt | Creation timestamp |
| updatedAt | Last update timestamp |

**Product–Category Relationship**

Each product belongs to one category, while one category can contain multiple products.

The relationship is implemented using:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "category_id", nullable = false)
private Category category;
```

The frontend sends `categoryId` when creating or updating a product. The backend verifies that the category exists before associating it with the product.

**API Endpoints**

| HTTP Method | Endpoint | Description | Status |
|---|---|---|---|
| GET | `/api/products` | Get all products | 200 |
| GET | `/api/products/{id}` | Get product by ID | 200 |
| POST | `/api/products` | Create product | 201 |
| PUT | `/api/products/{id}` | Update product | 200 |
| DELETE | `/api/products/{id}` | Delete product | 204 |

## Exception Handling

The project uses custom exceptions and a centralized `GlobalExceptionHandler`.

| Exception | HTTP Status | Description |
|---|---|---|
| ResourceNotFoundException | 404 Not Found | Requested resource does not exist |
| DuplicateResourceException | 409 Conflict | Duplicate resource detected |
| MethodArgumentNotValidException | 400 Bad Request | Request validation failed |
| Unexpected Exception | 500 Internal Server Error | Unexpected application error |

Errors are returned using a consistent `ApiErrorResponse` structure.

Example:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Category not found with ID: 999",
  "path": "/api/categories/999",
  "timestamp": "2026-12-05T11:09:59"
}
```

## Validation

Jakarta Bean Validation is used to validate incoming request DTOs.

Examples:

- Required category and product names.
- Maximum name and description lengths.
- Positive product prices.
- Non-negative stock quantities.
- Required and positive category IDs.

## Testing

Run the following command to clean, compile, and execute automated tests:

```bash
./mvnw clean test
```

Expected result:

```text
BUILD SUCCESS
```

API endpoints have also been tested using Postman.

## Development Progress

- [x] Mac development environment setup
- [x] Java 21 configuration
- [x] Maven Wrapper setup
- [x] Docker Desktop setup
- [x] PostgreSQL 17 Docker container
- [x] Spring Boot project initialization
- [x] PostgreSQL integration
- [x] Category Entity
- [x] Category Repository
- [x] Category Service
- [x] Category Controller
- [x] Category Request and Response DTOs
- [x] Category request validation
- [x] Custom exception handling
- [x] Global exception handling
- [x] Correct HTTP response status codes
- [x] Product Entity
- [x] Product Repository
- [x] Product Request and Response DTOs
- [x] Product Service
- [x] Product Controller
- [x] Product–Category relationship
- [x] Product CRUD API testing

## Upcoming Development

- [ ] User Management
- [ ] User Registration and Login
- [ ] BCrypt Password Encryption
- [ ] Spring Security
- [ ] JWT Authentication
- [ ] Role-Based Authorization (ADMIN / CUSTOMER)
- [ ] Shopping Cart Management
- [ ] Order Management
- [ ] Payment Integration
- [ ] React Frontend
- [ ] React Native Mobile Application

## Future Vision

ShopSphere is being developed as a full-stack e-commerce platform with a Spring Boot backend, PostgreSQL database, and eventually web and mobile clients.

The same backend APIs will be designed to support both the React web application and a future React Native mobile application.
