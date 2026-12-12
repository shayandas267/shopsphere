# ShopSphere – E-Commerce Backend

ShopSphere is a RESTful e-commerce backend application built using Spring Boot and PostgreSQL. It provides user authentication, product and category management, shopping cart functionality, order processing, admin operations, and Razorpay payment integration.

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0
- **Build Tool:** Maven
- **Database:** PostgreSQL 17
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security, JWT, BCrypt
- **Payment Gateway:** Razorpay
- **Containerization:** Docker
- **API Testing:** Postman
- **Version Control:** Git & GitHub

## Features

### 1. Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based authorization.
- CUSTOMER and ADMIN roles.
- Stateless authentication.

### 2. User Management
- User registration.
- User authentication.
- User information management.
- Role-based access control.

### 3. Category Management
- Create categories.
- Retrieve categories.
- Update categories.
- Delete categories.
- Request validation.
- Duplicate category prevention.

### 4. Product Management
- Create products.
- Retrieve products.
- Update products.
- Delete products.
- Product-category association.
- Price and stock management.
- Stock availability validation.

### 5. Cart Management
- Retrieve authenticated user's cart.
- Add products to cart.
- Update item quantities.
- Remove individual cart items.
- Clear the cart.
- Automatic subtotal and total calculation.
- Stock availability validation.

### 6. Order Management
- Place orders using cart items.
- Retrieve customer orders.
- Retrieve individual order details.
- Cancel pending orders.
- Store product name and price snapshots.
- Maintain order statuses:
  - PENDING
  - CONFIRMED
  - SHIPPED
  - DELIVERED
  - CANCELLED

### 7. Admin Order Management
- Retrieve all customer orders.
- Update order statuses.
- Manage order processing.
- Role-based access restricted to ADMIN.

### 8. Razorpay Payment Integration
- Create Razorpay payment orders.
- Generate payment records in PostgreSQL.
- Verify Razorpay payment signatures.
- Fetch and validate payment details from Razorpay.
- Validate payment amount and currency.
- Handle successful payments.
- Record failed payment attempts.
- Deduct product stock after successful payment.
- Confirm orders after successful payment.
- Clear the shopping cart after successful payment.
- Support Razorpay Test Mode.

**Payment Flow:**

1. Customer places an order.
2. ShopSphere creates a Razorpay order.
3. Payment details are stored in the database.
4. Customer completes payment through Razorpay Checkout.
5. Backend verifies the payment signature.
6. Backend validates payment details with Razorpay.
7. Payment status is updated to SUCCESS.
8. Order status changes to CONFIRMED.
9. Product stock is deducted.
10. Shopping cart is cleared.

Note: Razorpay Checkout frontend integration is planned for a later phase. Payment failure endpoint implementation is complete; end-to-end failure testing is pending Checkout integration.

## Project Structure

```text
src/main/java/com/shopsphere/
│
├── cart/
├── category/
├── common/
│   ├── dto/
│   └── exception/
├── order/
│   └── dto/
├── payment/
│   ├── dto/
│   ├── Payment.java
│   ├── PaymentController.java
│   ├── PaymentService.java
│   ├── PaymentRepository.java
│   ├── PaymentStatus.java
│   └── RazorpayConfig.java
├── product/
├── user/
│
└── ShopsphereApplication.java
```

## Prerequisites

Make sure the following are installed:

- Java 21
- Docker Desktop
- Git
- Maven (or use the included Maven Wrapper)
- Postman

## Database Setup

ShopSphere uses PostgreSQL running inside Docker.

Start Docker Desktop:

```bash
open -a Docker
```

Start the PostgreSQL container:

```bash
docker start shopsphere-postgres
```

Database configuration:

| Property | Value |
|---|---|
| Database | shopsphere |
| Username | shopsphere_user |
| Port | 5432 |
| PostgreSQL Version | 17 |

## Environment Variables

Configure the following environment variables in your shell configuration (`~/.zshrc`).

```bash
export JWT_SECRET="YOUR_JWT_SECRET"

export RAZORPAY_KEY_ID="YOUR_RAZORPAY_KEY_ID"
export RAZORPAY_KEY_SECRET="YOUR_RAZORPAY_KEY_SECRET"
```

Load the variables:

```bash
source ~/.zshrc
```

**Important:** Never commit actual API keys, JWT secrets, or other credentials to GitHub.

## Application Configuration

The application uses the following configuration in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shopsphere
spring.datasource.username=shopsphere_user
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080

razorpay.key-id=${RAZORPAY_KEY_ID}
razorpay.key-secret=${RAZORPAY_KEY_SECRET}
```

Configure the database password according to your local PostgreSQL setup.

## Run the Application

Navigate to the project directory:

```bash
cd ~/shopsphere/shopsphere
```

Compile the project:

```bash
./mvnw clean compile
```

Run the application:

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

## Payment API Endpoints

All payment endpoints require JWT authentication.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments/orders/{orderId}` | Create Razorpay payment order |
| POST | `/api/payments/verify` | Verify successful payment |
| POST | `/api/payments/failure` | Record failed payment |

### Create Payment

```http
POST /api/payments/orders/{orderId}
```

Creates a Razorpay order for an authenticated customer's pending ShopSphere order.

### Verify Payment

```http
POST /api/payments/verify
```

Verifies the Razorpay payment signature and validates the payment details before confirming the ShopSphere order.

### Record Payment Failure

```http
POST /api/payments/failure
```

Records a failed payment after validating its details against Razorpay.

## Exception Handling

The application provides centralized exception handling for:

- Resource not found – HTTP 404
- Duplicate resource – HTTP 409
- Validation errors – HTTP 400
- Illegal argument errors – HTTP 409
- Unexpected server errors – HTTP 500

## Security

- JWT-based authentication.
- BCrypt password hashing.
- Stateless session management.
- Role-based endpoint authorization.
- Protected customer and admin APIs.
- Razorpay payment signature verification.
- Server-side payment validation.

## Future Enhancements

- React Native mobile application.
- React-based frontend.
- Razorpay Checkout frontend integration.
- Automated payment failure and retry testing.
- Order tracking.
- Product reviews and ratings.
- Email notifications.
- Automated unit and integration testing.

## License

This project is developed for learning and educational purposes.