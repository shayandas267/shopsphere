# ShopSphere – E-Commerce Backend

ShopSphere is a RESTful e-commerce backend application built using Java and Spring Boot. It provides APIs for user management, product and category management, JWT-based authentication, shopping cart operations, and order processing.

The project is being developed from scratch to understand and implement real-world backend development concepts and industry-standard practices.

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
- User registration and login.
- JWT token generation and validation.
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

**Supported Roles:**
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
- Update cart item quantities.
- Remove individual products from the cart.
- Clear all cart items.
- Calculate individual item subtotals.
- Calculate the total cart amount.
- Validate product availability and stock quantity.
- Ensure users can manage only their own carts.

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

### 6. Order Management

Implemented an order processing system that allows authenticated customers to place orders using their shopping carts.

**Features:**
- Place orders directly from the customer's cart.
- Automatically generate order records.
- Store individual order items.
- Preserve product names and prices at the time of purchase.
- Calculate individual item subtotals and total order amount.
- Validate product stock before placing an order.
- Automatically deduct purchased quantities from product stock.
- Automatically clear the shopping cart after successful order placement.
- Retrieve all orders belonging to the authenticated customer.
- Retrieve a specific order belonging to the authenticated customer.
- Cancel eligible orders.
- Restore product stock when an order is cancelled.
- Preserve cancelled orders and their order history.

**Customer API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Place a new order from cart |
| GET | `/api/orders` | Retrieve customer's orders |
| GET | `/api/orders/{orderId}` | Retrieve a specific customer order |
| PUT | `/api/orders/{orderId}/cancel` | Cancel an eligible order |

**Place Order**

`POST /api/orders`

No request body is required. The application uses the authenticated user's cart.

**Order Response Example:**

```json
{
  "orderId": 1,
  "status": "PENDING",
  "items": [
    {
      "productId": 2,
      "productName": "iPhone 17",
      "price": 79999.00,
      "quantity": 2,
      "subtotal": 159998.00
    }
  ],
  "totalAmount": 159998.00
}
```

**Order Cancellation Rules:**
- Orders with `PENDING` or `CONFIRMED` status can be cancelled.
- Orders with `SHIPPED` or `DELIVERED` status cannot be cancelled.
- Cancelled orders cannot be cancelled again.
- Product stock is restored when an eligible order is cancelled.
- Order records are retained for order history.

### 7. Admin Order Management

Implemented administrative functionality for managing customer orders.

**Features:**
- Retrieve all customer orders.
- View orders across all customers.
- Update order status.
- Validate allowed order status transitions.
- Restrict administrative operations to ADMIN users.

**Admin API Endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/orders/admin` | Retrieve all customer orders |
| PATCH | `/api/orders/admin/{orderId}/status` | Update order status |

**Update Order Status**

`PATCH /api/orders/admin/1/status`

Request Body:

```json
{
  "status": "CONFIRMED"
}
```

**Supported Order Statuses:**

- `PENDING`
- `CONFIRMED`
- `SHIPPED`
- `DELIVERED`
- `CANCELLED`

**Allowed Status Transitions:**

| Current Status | Allowed Next Status |
|---|---|
| PENDING | CONFIRMED |
| CONFIRMED | SHIPPED |
| SHIPPED | DELIVERED |
| DELIVERED | None |
| CANCELLED | None |

Invalid status transitions are rejected.

## Security Rules

The application uses Spring Security and JWT-based authentication to protect APIs.

| Resource | Access |
|---|---|
| Authentication APIs | Public |
| GET Category APIs | Public |
| GET Product APIs | Public |
| Create/Update/Delete Categories | ADMIN |
| Create/Update/Delete Products | ADMIN |
| Cart APIs | Authenticated users |
| Customer Order APIs | Authenticated users |
| Admin Order APIs | ADMIN |

Customers can access only their own carts and orders. Administrative order operations are restricted to users with the ADMIN role.

## Database Design

ShopSphere currently uses PostgreSQL with Hibernate/JPA for database persistence.

**Main Entities:**
- User
- Category
- Product
- Cart
- CartItem
- Order
- OrderItem

**Entity Relationships:**
- A Category can have multiple Products.
- A User can have one Cart.
- A Cart can contain multiple CartItems.
- Each CartItem references one Product.
- A User can have multiple Orders.
- An Order can contain multiple OrderItems.
- Each OrderItem references one Product.

## Exception Handling & Validation

Implemented centralized exception handling and request validation.

**Features:**
- Global exception handling using `@RestControllerAdvice`.
- Resource-not-found handling.
- Duplicate-resource handling.
- Request validation using Jakarta Bean Validation.
- Meaningful error responses.
- Product stock validation.
- Invalid order operation handling.
- HTTP `404 NOT FOUND`, `400 BAD REQUEST`, `409 CONFLICT`, and `500 INTERNAL SERVER ERROR` responses.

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
├── order/
│   ├── Order.java
│   ├── OrderItem.java
│   ├── OrderStatus.java
│   ├── OrderRepository.java
│   ├── OrderService.java
│   ├── OrderController.java
│   └── dto/
│
└── common/
    ├── exception/
    └── dto/
```

*Note: This represents the main module organization.*

## Prerequisites

Make sure you have the following installed:

- Java 21
- Docker Desktop
- Git
- PostgreSQL 17 (or use Docker)
- Postman

## Database Configuration

ShopSphere uses PostgreSQL.

Configure the database in `src/main/resources/application.properties`:

```properties
spring.application.name=shopsphere

spring.datasource.url=jdbc:postgresql://localhost:5432/shopsphere
spring.datasource.username=shopsphere_user
spring.datasource.password=YOUR_DATABASE_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080
```

Replace `YOUR_DATABASE_PASSWORD` with your configured PostgreSQL password.

## Running the Project

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd shopsphere
```

Navigate into the project directory containing `pom.xml` and `mvnw` if necessary.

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
  -e POSTGRES_PASSWORD=YOUR_DATABASE_PASSWORD \
  -p 5432:5432 \
  -v shopsphere-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

Use the same password in `application.properties`.

### 4. Configure JWT Secret

Set the `JWT_SECRET` environment variable using the secret expected by the application's JWT configuration.

Do not commit your actual JWT secret to GitHub.

### 5. Run the Spring Boot Application

From the project root directory:

```bash
./mvnw spring-boot:run
```

The application will start at:

`http://localhost:8080`

## Running Tests

Run the following command:

```bash
./mvnw clean test
```

## API Testing with Postman

Use Postman to test the REST APIs.

For protected endpoints:

1. Register a user.
2. Login using the registered credentials.
3. Copy the generated JWT access token.
4. Select Bearer Token in Postman Authorization.
5. Paste the JWT token.
6. Send requests to protected endpoints.

For ADMIN endpoints, use an account with the ADMIN role.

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
- [x] Order Management
- [x] Order Cancellation
- [x] Admin Order Management
- [ ] Payment Integration
- [ ] Order Tracking
- [ ] Product Search and Filtering
- [ ] Pagination and Sorting
- [ ] Automated Unit and Integration Testing

## Future Enhancements

- Payment Gateway Integration
- Order Tracking
- Order History Improvements
- Product Search and Filtering
- Pagination and Sorting
- Inventory Management Improvements
- Unit and Integration Testing
- React Native Mobile Application

---

**ShopSphere** – Building a scalable e-commerce backend using Java and Spring Boot.