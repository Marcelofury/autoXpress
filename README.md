# AutoXpress API

Backend REST API for **AutoXpress Uganda Limited** (Kisenyi, Kampala) — a sales, import, inventory, and tire-clinic management system built with Spring Boot and MySQL.

The API handles core business operations for tires/spare parts: product and customer management, cash/deferred sales, payments, import stock-in, clinic jobs, and basic stock reports.

## Tech Stack

- **Java:** 25
- **Framework:** Spring Boot 4.2.0
- **Data Access:** Spring Data JPA (Hibernate)
- **Database:** MySQL 8+
- **Build Tool:** Maven (Maven Wrapper included)
- **Validation:** Jakarta Bean Validation
- **API Testing:** Postman

## Features

- User login (username/password, SHA-256 password verification)
- Product management (create, list, search by name)
- Customer management (create, list active customers)
- Sales processing (CASH/DEFERRED, line items, totals, balance, status)
- Payment recording against sales
- Import batch recording (stock-in + resale price update)
- Clinic job recording (labor + parts, stock deduction)
- Low-stock report (`quantityOnHand <= reorderLevel`)

## Project Structure

```text
src/main/java/com/autoxpress/
├── AutoxpressApiApplication.java      # Spring Boot entry point
├── config/
│   └── CorsConfig.java
├── controller/                        # REST endpoints
│   ├── AuthController.java
│   ├── ProductController.java
│   ├── CustomerController.java
│   ├── SaleController.java
│   ├── PaymentController.java
│   ├── ImportController.java
│   ├── ClinicJobController.java
│   └── ReportController.java
├── dto/                               # Request/response records
├── entity/                            # JPA entities (table mappings)
├── repository/                        # Spring Data JPA repositories
├── service/                           # Business logic / transactions
└── exception/
    └── ApiExceptionHandler.java       # JSON error responses
```

## Domain Model

Main tables/entities:

| Area | Tables |
|---|---|
| Security | `app_user` |
| Catalog | `category`, `product`, `inventory` |
| Purchasing/Imports | `supplier`, `import_batch`, `import_batch_item` |
| Sales | `customer`, `sale`, `sale_item`, `payment` |
| Tire Clinic | `clinic_job`, `clinic_job_item` |

## Prerequisites

- JDK 25 (or compatible JDK configured for the project)
- MySQL 8+
- Maven 3.9+ (optional if using `mvnw`/`mvnw.cmd`)
- Postman (for API testing)

## Database Setup

1. Create the database and tables in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS autoxpress;
```

2. Run the project SQL DDL script to create all required tables (the application uses `spring.jpa.hibernate.ddl-auto=validate`, so tables must already exist).

3. (Optional) Insert seed/demo data. Example users (passwords shown in plain text for demo only):

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `sales` | `sales123` | SALES |
| `tech` | `tech123` | TECHNICIAN |

> Passwords are stored as SHA-256 hashes in `app_user.password_hash`.

## Configuration

Update `src/main/resources/application.properties` for your local MySQL setup:

```properties
spring.application.name=autoxpress-api

spring.datasource.url=jdbc:mysql://localhost:3306/autoxpress
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false

server.port=8080
```

## Run the Application

### Windows (PowerShell / CMD)

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

The API starts at: `http://localhost:8080`

### Build JAR

```powershell
.\mvnw.cmd -DskipTests clean package
```

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/login` | Authenticate user |
| GET | `/api/products` | List products (optional `?q=` search) |
| POST | `/api/products` | Create product |
| GET | `/api/customers` | List active customers |
| POST | `/api/customers` | Create customer |
| POST | `/api/sales` | Create sale (CASH/DEFERRED) |
| POST | `/api/payments` | Record payment for a sale |
| POST | `/api/imports` | Create import batch (stock-in) |
| POST | `/api/clinic-jobs` | Create tire clinic job |
| GET | `/api/reports/low-stock` | List low-stock products |

## Sample Requests

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

### Create Product

```http
POST /api/products
Content-Type: application/json

{
  "sku": "TIR-PIRE-225-60R17",
  "name": "Pirelli Scorpion 225/60R17",
  "productType": "TIRE",
  "categoryId": 1,
  "brand": "Pirelli",
  "vehicleType": "SUV",
  "sizeSpec": "225/60R17",
  "unit": "PIECE",
  "reorderLevel": 5,
  "resalePrice": 520000.00,
  "active": true
}
```

### Create Sale (Cash)

```http
POST /api/sales
Content-Type: application/json

{
  "customerId": 1,
  "paymentMode": "CASH",
  "discount": 0,
  "amountPaid": 840000.00,
  "method": "CASH",
  "userId": 2,
  "dueDate": null,
  "lines": [
    {
      "productId": 1,
      "quantity": 2,
      "unitPrice": 420000.00
    }
  ]
}
```

### Create Sale (Deferred)

```http
POST /api/sales
Content-Type: application/json

{
  "customerId": 2,
  "paymentMode": "DEFERRED",
  "discount": 10000.00,
  "amountPaid": 200000.00,
  "method": "MOBILE_MONEY",
  "userId": 2,
  "dueDate": "2026-06-30",
  "lines": [
    {
      "productId": 2,
      "quantity": 1,
      "unitPrice": 310000.00
    }
  ]
}
```

## Business Rules (Current Implementation)

- Sales and import/clinic operations run in transactional service methods.
- Stock is checked before deduction; insufficient stock returns a `400` error.
- Sale totals are calculated server-side (`subtotal`, `discount`, `total`, `balance`, `status`).
- `DEFERRED` sales require a due date.
- Payments cannot exceed the outstanding sale balance.
- Imports increase inventory and update product resale price.

## Error Handling

Validation/business-rule failures return JSON error responses, for example:

```json
{
  "error": "Not enough stock for Dunlop Grandtrek 265/65R17"
}
```

## Testing

A Postman collection can be used to test the API end-to-end (Auth, Products, Customers, Sales, Payments, Imports, Clinic Jobs, Reports), including negative cases such as:

- wrong login credentials
- insufficient stock
- overpayment

Recommended manual verification after API calls:

- check API JSON response/status code in Postman
- verify affected rows in MySQL (`sale`, `sale_item`, `payment`, `inventory`, etc.)

## Notes

- `spring.jpa.hibernate.ddl-auto=validate` is enabled: entity mappings must match the existing MySQL schema.
- The current version focuses on backend API and Postman testing (no frontend UI).
- Database-level triggers/views/procedures can be added as a next enhancement.

## Author

Butera Marcel  
AutoXpress Uganda Limited - Software Engineering Project
