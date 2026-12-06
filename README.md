
# ShopSphere - E-Commerce Backend

ShopSphere is a RESTful e-commerce backend application built using Spring Boot. It provides APIs for managing users, products, categories, authentication, authorization, and shopping carts.

The project is being developed from scratch to understand and implement real-world backend development concepts using Java and Spring Boot.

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
- **Containerization:** Docker

## Implemented Modules

### 1. Category Management

Implemented CRUD operations for managing product categories.

**Features:**
- Create a category.
- Retrieve all categories.
- Retrieve a category by ID.
- Update an existing category.
- Delete a category.
- Validate category input.
- Automatically maintain creation and update timestamps.

**API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/categories` | Get all categories |
| GET | `/api/categories/{id}` | Get category by ID |
| POST | `/api/categories` | Create category |
| PUT | `/api/categories/{id}` | Update category |
| DELETE | `/api/categories/{id}` | Delete category |

### 2. Product Management

Implemented CRUD operations for managing products.

**Features:**
- Create products.
- Retrieve all products.
- Retrieve a product by ID.
- Update product details.
- Delete products.
- Associate products with categories.
- Manage product prices and stock quantities.
- Validate product information.

**API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

### 3. User Management

Implemented user registration and user-related functionality.

**Features:**
- Register new users.
- Store user information.
- Encrypt passwords using BCrypt.
- Assign CUSTOMER role by default during registration.
- Support CUSTOMER and ADMIN roles.
- Retrieve authenticated user information.

### 4. Authentication & Authorization

Implemented JWT-based authentication using Spring Security.

**Features:**
- User registration.
- User login.
- JWT token generation.
- JWT token validation.
- Stateless authentication.
- Password verification using BCrypt.
- Role-based authorization.
- Secure protected API endpoints.
- Retrieve currently authenticated user details.

**API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate user and generate JWT |
| GET | `/api/auth/me` | Get authenticated user details |

**Security Rules:**

| Resource | Access |
|---|---|
| Authentication APIs | Public |
| GET Category APIs | Public |
| GET Product APIs | Public |
| Create/Update/Delete Categories | ADMIN |
| Create/Update/Delete Products | ADMIN |
| Cart APIs | Authenticated users |

**Roles:**
- `CUSTOMER`
- `ADMIN`

JWT tokens expire after one hour.

### 5. Cart Management

Implemented a user-specific shopping cart system.

**Features:**
- Automatically create a cart for a user when needed.
- Retrieve the authenticated user's cart.
- Add products to the cart.
- Automatically increase quantity when the same product is added again.
- Update the quantity of cart items.
- Remove individual products from the cart.
- Clear all cart items.
- Calculate individual item subtotals.
- Calculate the total cart amount.
- Validate product availability and stock quantity.
- Ensure each user can manage only their own cart.

**API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/cart` | Retrieve current user's cart |
| POST | `/api/cart/items` | Add a product to cart |
| PUT | `/api/cart/items/{productId}` | Update cart item quantity |
| DELETE | `/api/cart/items/{productId}` | Remove a product from cart |
| DELETE | `/api/cart` | Clear all cart items |

**Add Product to Cart**

`POST /api/cart/items`

Request Body:

```json
{
  "productId": 2,
  "quantity": 2
}
```

**Update Cart Item**

`PUT /api/cart/items/{productId}`

Request Body:

```json
{
  "quantity": 5
}
```

**Cart Response Example**

```json
{
  "cartId": 1,
  "items": [
    {
      "productId": 2,
      "productName": "iPhone 17",
      "price": 79999.00,
      "quantity": 2,
      "subtotal": 159998.00
    }
  ],
  "totalAmount": 159998.00,
  "createdAt": "2026-12-06T10:00:00",
  "updatedAt": "2026-12-06T10:30:00"
}
```

### Cart Database Relationships

- One User has one Cart.
- One Cart can contain multiple CartItems.
- Each CartItem references one Product.
- A unique constraint prevents duplicate entries for the same product in a cart.
- Removing cart items also removes their associated database records.

## Database Design

The application currently uses PostgreSQL with Hibernate/JPA for database persistence.

Main entities:

- User
- Category
- Product
- Cart
- CartItem

Entity relationships:

- A Category can have multiple Products.
- A User can have one Cart.
- A Cart can have multiple CartItems.
- Each CartItem references one Product.

## Exception Handling & Validation

- Centralized global exception handling.
- Request validation using Jakarta Bean Validation.
- Meaningful error responses.
- Resource-not-found handling.
- Validation of required fields and quantity constraints.
- Product stock validation during cart operations.

## Project Structure

```text
src/main/java/com/shopsphere/
│
├── category/
│   ├── Category.java
│   ├── CategoryRepository.java
│   ├── CategoryService.java
│   ├── CategoryController.java
│   └── dto/
│
├── product/
│   ├── Product.java
│   ├── ProductRepository.java
│   ├── ProductService.java
│   ├── ProductController.java
│   └── dto/
│
├── user/
│   ├── User.java
│   ├── UserRepository.java
│   ├── UserService.java
│   ├── UserController.java
│   ├── SecurityConfig.java
│   └── dto/
│
├── cart/
│   ├── Cart.java
│   ├── CartItem.java
│   ├── CartRepository.java
│   ├── CartItemRepository.java
│   ├── CartService.java
│   ├── CartController.java
│   └── dto/
│
└── common/
    └── exception/
```

*Note: The structure above represents the main module organization.*

## Prerequisites

Make sure you have the following installed:

- Java 21
- Docker Desktop
- Git
- PostgreSQL 17 (or use Docker)
- Postman

## Database Configuration

ShopSphere uses PostgreSQL.

The current database configuration in `application.properties`:

```properties
spring.application.name=shopsphere

spring.datasource.url=jdbc:postgresql://localhost:5432/shopsphere
spring.datasource.username=shopsphere_user
spring.datasource.password=shopsphere_pass
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080
```

## Running the Project

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd shopsphere
```

### 2. Start Docker Desktop

Make sure Docker Desktop is running.

### 3. Start PostgreSQL Container

If the PostgreSQL container already exists:

```bash
docker start shopsphere-postgres
```

If you haven't created the container yet:

```bash
docker run --name shopsphere-postgres \
  -e POSTGRES_DB=shopsphere \
  -e POSTGRES_USER=shopsphere_user \
  -e POSTGRES_PASSWORD=shopsphere_pass \
  -p 5432:5432 \
  -v shopsphere-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

### 4. Run the Spring Boot Application

From the project root directory:

```bash
./mvnw spring-boot:run
```

The application will start at:

```text
http://localhost:8080
```

## Running Tests

Run the following command:

```bash
./mvnw clean test
```

## API Testing

Use Postman to test the REST APIs.

For protected endpoints:

1. Register a user.
2. Login using the registered credentials.
3. Copy the generated JWT token.
4. Select Bearer Token in Postman Authorization.
5. Paste the JWT token.
6. Send requests to protected endpoints.

## Development Progress

- [x] Project setup
- [x] PostgreSQL database integration
- [x] Category Management
- [x] Product Management
- [x] User Management
- [x] JWT Authentication
- [x] Role-Based Authorization
- [x] Global Exception Handling
- [x] Request Validation
- [x] Cart Management
- [ ] Order Management
- [ ] Payment Integration
- [ ] Order Tracking

## Future Enhancements

- Order Management
- Payment Gateway Integration
- Order History
- Order Status Tracking
- Product Search and Filtering
- Pagination and Sorting
- Inventory Management Improvements
- Unit and Integration Testing

---

**ShopSphere** – Building a scalable e-commerce backend using Java and Spring Boot.
