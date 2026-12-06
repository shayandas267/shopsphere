# ShopSphere – E-Commerce Backend

ShopSphere is a RESTful e-commerce backend application built using Spring Boot. It provides APIs for managing product categories, products, user registration, authentication, and role-based access control.

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0
- **Build Tool:** Maven
- **Database:** PostgreSQL 17
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security
- **Authentication:** JWT (JSON Web Token)
- **Password Encryption:** BCrypt
- **API Testing:** Postman
- **Version Control:** Git & GitHub

## Features

### 1. Category Management
- Create a category.
- Retrieve all categories.
- Retrieve a category by ID.
- Update category details.
- Delete a category.
- Validate category data.
- Prevent duplicate category names.

### 2. Product Management
- Create a product.
- Retrieve all products.
- Retrieve a product by ID.
- Update product details.
- Delete a product.
- Associate products with categories.
- Manage product price and stock quantity.

### 3. User Management
- User registration.
- User login.
- Secure password storage using BCrypt.
- Retrieve currently authenticated user details.

### 4. Authentication & Authorization
- JWT-based stateless authentication.
- JWT access token generation and validation.
- Role-based access control.
- Two user roles: `CUSTOMER` and `ADMIN`.
- Public registration automatically assigns the `CUSTOMER` role.
- Protected endpoints require a valid JWT.
- Administrative operations are restricted to `ADMIN`.

## Project Architecture

The application follows a layered architecture:

```text
Client / Postman
       |
       v
   Controller
       |
       v
    Service
       |
       v
   Repository
       |
       v
   PostgreSQL
```

**Layer Responsibilities:**

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic.
- **Repository:** Handles database operations.
- **Entity:** Represents database tables.
- **DTO:** Controls request and response data.
- **Security:** Handles authentication and authorization.
- **Exception Handler:** Handles application errors globally.

## Project Structure

```text
src/main/java/com/shopsphere/
│
├── common/
│   ├── dto/
│   └── exception/
│
├── category/
│   ├── dto/
│   ├── Category.java
│   ├── CategoryRepository.java
│   ├── CategoryService.java
│   └── CategoryController.java
│
├── product/
│   ├── dto/
│   ├── Product.java
│   ├── ProductRepository.java
│   ├── ProductService.java
│   └── ProductController.java
│
├── user/
│   ├── dto/
│   ├── User.java
│   ├── Role.java
│   ├── UserRepository.java
│   ├── UserService.java
│   ├── AuthController.java
│   ├── SecurityConfig.java
│   ├── PasswordConfig.java
│   ├── CustomUserDetailsService.java
│   ├── JwtConfig.java
│   └── JwtService.java
│
└── ShopsphereApplication.java
```

## Database Configuration

ShopSphere uses PostgreSQL as its relational database.

**Database details:**

| Property | Value |
|---|---|
| Database | shopsphere |
| Username | shopsphere_user |
| Port | 5432 |
| PostgreSQL Version | 17 |

The database connection is configured in:

`src/main/resources/application.properties`

### Start PostgreSQL using Docker

Start Docker Desktop and run:

```bash
docker start shopsphere-postgres
```

The PostgreSQL container uses a persistent Docker volume to retain database data.

## Environment Configuration

ShopSphere uses an environment variable to configure the JWT signing secret.

Generate a secure secret:

```bash
openssl rand -base64 32
```

Add it to your `~/.zshrc` file:

```bash
export JWT_SECRET='your-generated-secret'
```

Reload the configuration:

```bash
source ~/.zshrc
```

Verify that the variable is available without printing its value:

```bash
if [ -n "$JWT_SECRET" ]; then
  echo "JWT_SECRET available"
else
  echo "JWT_SECRET missing"
fi
```

**Note:** Never commit your actual JWT secret to GitHub.

## Running the Application

### Prerequisites

- Java 21
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd shopsphere
```

### 2. Start PostgreSQL

```bash
open -a Docker
docker start shopsphere-postgres
```

### 3. Load JWT configuration

```bash
source ~/.zshrc
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The backend server runs at:

`http://localhost:8080`

## API Endpoints

### Authentication APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate user | Public |
| GET | `/api/auth/me` | Get current user details | Authenticated |

### Category APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/categories` | Get all categories | Public |
| GET | `/api/categories/{id}` | Get category by ID | Public |
| POST | `/api/categories` | Create category | ADMIN |
| PUT | `/api/categories/{id}` | Update category | ADMIN |
| DELETE | `/api/categories/{id}` | Delete category | ADMIN |

### Product APIs

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/products` | Get all products | Public |
| GET | `/api/products/{id}` | Get product by ID | Public |
| POST | `/api/products` | Create product | ADMIN |
| PUT | `/api/products/{id}` | Update product | ADMIN |
| DELETE | `/api/products/{id}` | Delete product | ADMIN |

## Role-Based Access Control

ShopSphere supports two roles:

**CUSTOMER**
- Register and log in.
- View products.
- View categories.
- Access their own profile.

**ADMIN**
- All CUSTOMER permissions.
- Create, update, and delete products.
- Create, update, and delete categories.

Public registration always assigns the `CUSTOMER` role. ADMIN privileges must be assigned separately.

## JWT Authentication Flow

1. User registers with name, email, and password.
2. Password is encrypted using BCrypt before storage.
3. User logs in with registered credentials.
4. Backend verifies the credentials.
5. Backend generates a JWT access token.
6. Client sends the token in subsequent protected requests.

Use the following authorization header:

```http
Authorization: Bearer <your-access-token>
```

JWT tokens expire after one hour.

## Error Handling

The application uses a centralized global exception handler.

Common HTTP status codes:

| Status Code | Description |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |

## Running Tests

Execute the following command:

```bash
./mvnw clean test
```

## Future Enhancements

- Shopping cart management.
- Order management.
- Payment integration.
- Product search and filtering.
- Pagination and sorting.
- Inventory management.
- Frontend integration using React.
- Mobile application integration using React Native.

---

**ShopSphere** – Building a scalable e-commerce backend with Spring Boot.