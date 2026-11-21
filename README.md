# ShopSphere

ShopSphere is a full-stack e-commerce application currently under development. The project is being built with a Spring Boot backend, PostgreSQL database, and a planned React frontend and React Native mobile application.

## Technology Stack

### Backend
- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Hibernate
- Maven
- Jakarta Validation
- REST APIs

### Database
- PostgreSQL 17
- Docker

### Development Tools
- IntelliJ IDEA
- Visual Studio Code
- Docker Desktop
- Postman
- DBeaver

## Project Architecture

ShopSphere follows a layered backend architecture.

```text
Client (Postman / React / React Native)
                  |
                  v
          REST Controller
                  |
                  v
             Service
                  |
                  v
            Repository
                  |
                  v
        Hibernate / JPA
                  |
                  v
           PostgreSQL
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and API responses |
| Service | Contains business logic and application rules |
| Repository | Handles database operations |
| Entity | Defines database entities and table mappings |
| PostgreSQL | Stores application data |

Spring's Dependency Injection manages the relationships between these components.

## Current Project Structure

```text
shopsphere/
│
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── shopsphere/
│   │   │           ├── ShopsphereApplication.java
│   │   │           │
│   │   │           └── category/
│   │   │               ├── Category.java
│   │   │               ├── CategoryRepository.java
│   │   │               ├── CategoryService.java
│   │   │               └── CategoryController.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java 21
- Docker Desktop
- Git
- Visual Studio Code or IntelliJ IDEA

Maven is included through the Maven Wrapper (`mvnw`), so a separate Maven installation is not required to run the project.

## Database Configuration

ShopSphere uses PostgreSQL 17 running inside a Docker container.

### Database Details

| Configuration | Value |
|---|---|
| Database | shopsphere |
| Username | shopsphere_user |
| Password | shopsphere_pass |
| Host | localhost |
| Port | 5432 |
| Container | shopsphere-postgres |
| Docker Volume | shopsphere-postgres-data |

### Create PostgreSQL Container

The container was created using:

```bash
docker run --name shopsphere-postgres \
  -e POSTGRES_DB=shopsphere \
  -e POSTGRES_USER=shopsphere_user \
  -e POSTGRES_PASSWORD=shopsphere_pass \
  -p 5432:5432 \
  -v shopsphere-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

This command is for initial database setup only. Do not execute it again if the container already exists.

### Application Properties

Location:

`src/main/resources/application.properties`

```properties
spring.application.name=shopsphere

# PostgreSQL Configuration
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

**Note:** These database credentials are for local development only. Use environment variables and secure secrets management before deploying to production.

## Running the Application

Follow these steps whenever you want to start developing.

### 1. Start Docker Desktop

```bash
open -a Docker
```

Wait for Docker Desktop to finish starting.

### 2. Start PostgreSQL

```bash
docker start shopsphere-postgres
```

Verify the container:

```bash
docker ps
```

### 3. Navigate to the Project

```bash
cd ~/Developer/shopsphere/shopsphere
```

Open the project in VS Code:

```bash
code .
```

### 4. Start Spring Boot

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 5. Stop the Application

Press `Control + C` in the terminal running Spring Boot.

To stop PostgreSQL:

```bash
docker stop shopsphere-postgres
```

Docker Desktop can then be quit if no longer needed.

## Implemented Backend Module

### Category Management

The first backend module is Category Management.

**Entity: Category.java**

Represents the categories table.

Fields:

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key, automatically generated |
| name | String | Unique category name |
| description | String | Category description |
| createdAt | LocalDateTime | Creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

The entity uses JPA annotations and lifecycle callbacks to manage timestamps.

**Repository: CategoryRepository.java**

Extends `JpaRepository<Category, Long>` and provides database operations.

Additional method:

```java
boolean existsByNameIgnoreCase(String name);
```

**Service: CategoryService.java**

Contains the category business logic:

- Retrieve all categories.
- Retrieve a category by ID.
- Create a category.
- Check for duplicate category names.
- Update a category.
- Delete a category.

**Controller: CategoryController.java**

Base API path:

```text
/api/categories
```

## Category REST API Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | Retrieve all categories |
| GET | `/api/categories/{id}` | Retrieve category by ID |
| POST | `/api/categories` | Create a category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category |

### Example: Create Category

**Request**

```http
POST http://localhost:8080/api/categories
```

Content-Type: `application/json`

Request body:

```json
{
  "name": "Electronics",
  "description": "Electronic devices and accessories"
}
```

The backend checks for duplicate category names before saving the category.

## Testing

Run the project tests using:

```bash
./mvnw clean test
```

Postman is used to test REST API endpoints.

## Development Progress

### Completed

- [x] Mac development environment setup.
- [x] Java 21 installation.
- [x] Maven setup.
- [x] Docker Desktop setup.
- [x] PostgreSQL 17 container creation.
- [x] Spring Boot project initialization.
- [x] PostgreSQL database configuration.
- [x] Category entity implementation.
- [x] Category repository implementation.
- [x] Category service implementation.
- [x] Category REST controller implementation.
- [x] Basic layered architecture setup.

### Upcoming Development

- [ ] Complete Category API testing.
- [ ] Improve exception handling and HTTP responses.
- [ ] Introduce DTOs and request validation.
- [ ] Implement Product Management.
- [ ] Implement User Management.
- [ ] Implement Authentication and Authorization using JWT.
- [ ] Implement Shopping Cart.
- [ ] Implement Order Management.
- [ ] Implement Payment Integration.
- [ ] Develop React web frontend.
- [ ] Develop React Native mobile application.

## Future Architecture

The planned architecture will allow multiple frontend applications to communicate with the same backend.

```text
             ShopSphere Backend
             Spring Boot REST API
                      |
              PostgreSQL Database
                      |
          -------------------------
          |                       |
          v                       v
    React Web App          React Native App
```

Both frontend applications will share the same backend services and database.

---

**Project:** ShopSphere

**Status:** Backend foundation and Category Management module implemented.

**Backend Port:** 8080

**Database Port:** 5432