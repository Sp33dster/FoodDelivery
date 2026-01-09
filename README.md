# Food Delivery REST API (Spring Boot)

A simple Food Delivery REST service that exposes read-only food catalog and allows authenticated customers to create and browse their own orders. The API contract is defined via OpenAPI 3.0 and interfaces/models are generated with OpenAPI Generator.

## Key Features

- **Food catalog**: list all available foods
- **Orders**: create an order from a provided cart and browse customer-owned orders
- **Authentication**: Spring Security form login (session-based)
- **Ownership checks**: customer can access only their own orders
- **OpenAPI-driven design**: API interfaces and DTO models generated from OpenAPI spec
- **In-memory database**: H2 with initial dataset (`data.sql`)
- **Integration tests**: MockMvc + Spring Security test support

## Tech Stack

- Java + Spring Boot (MVC)
- Spring Security (formLogin, session cookies)
- Spring Data JPA + Hibernate
- H2 in-memory DB
- OpenAPI 3.0 + OpenAPI Generator
- JUnit 5 + MockMvc

## Domain Overview

Main domain entities:
- `Customer` (extends `Credentials`: `userName`, `password`) with balance and orders
- `Food`
- `Order` (`_order` table) with `OrderItem`s
- `Cart` (transient for `Customer`, used for order creation)

DTO / API models generated from OpenAPI:
- `FoodModel`
- `OrderModel`, `OrderItemModel`
- `CartModel`

Mapping layer:
- `FoodConverter`
- `CartConverter`
- `OrderItemConverter`
- `OrderConverter`

Business layer:
- `DefaultFoodDeliveryService` (transaction boundary + orchestration)
- `CartManager` (cart update logic with balance validation)
- `OrderManager` (order creation, balance update, cart reset)

## API Contract (OpenAPI)

### Authentication

All endpoints under `/api/**` require authentication.
- If not authenticated, the API responds with `401` and body: `Missing authentication`
  (configured via `CustomAuthenticationEntryPoint`).

Authentication mechanism:
- **Form login** (`POST /login`) with session cookie.

### Endpoints

#### FoodService
- `GET /api/foods`
  - **200 OK** → `FoodModel[]`
  - **401 Unauthorized** when not authenticated

#### OrderService
- `GET /api/orders`
  - **200 OK** → `OrderModel[]` for the authenticated user
  - **401 Unauthorized** when not authenticated

- `GET /api/orders/{orderId}`
  - **200 OK** → `OrderModel`
  - **403 Forbidden** if order is not owned by authenticated user
  - **404 Not Found** if order does not exist
  - **401 Unauthorized** when not authenticated

- `POST /api/orders`
  - Creates an order from request `CartModel`
  - **201 Created** → created `OrderModel`
  - **400 Bad Request** if cart is empty or customer balance is insufficient
  - **401 Unauthorized** when not authenticated

## Local Run

### Requirements
- JDK 17+ (recommended)
- Maven

### Configuration

The project uses H2 in-memory DB:

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=sa
spring.jpa.hibernate.ddl-auto=update
spring.sql.init.mode=always
spring.h2.console.enabled=true
```
## Initial Data

Initial data is loaded automatically from `data.sql` on application startup.

### Customers

- Smith / SmithSecret (balance: 100)
- Jane / JaneSecret (balance: 100)
- John / JohnSecret (balance: 10)

### Foods

- 5 food items are available in the catalog.

### Orders

- 2 sample orders exist and are owned by Smith.

---

## Running the Application

### Main Entrypoint

```text
pl.speedster.training.food.SpringApplicationStarter
```

## Error Handling

Global exception handling is implemented using `GlobalExceptionHandler`.

### Exception Mapping

| Exception                   | HTTP Status |
|----------------------------|-------------|
| NoSuchElementException     | 404 Not Found |
| IllegalArgumentException   | 400 Bad Request |
| IllegalStateException      | 400 Bad Request |
| LowBalanceException        | 400 Bad Request |
| AccessDeniedException      | 403 Forbidden |
| Any other exception        | 500 Internal Server Error |

### Unauthenticated Requests

All unauthenticated requests to `/api/**` endpoints return:

- **HTTP Status:** `401 Unauthorized`
- **Response body:** `Missing authentication`

---

## Testing

Integration tests are implemented in:

```
FoodDeliveryRestServiceTest
```
### Covered Scenarios

- Form login:
    - successful authentication
    - authentication failure
- Unauthorized access to `/api/**` endpoints
- Listing available foods
    - expected count: **5**
- Listing orders per user:
    - **Smith:** 2 orders
    - **Jane:** 0 orders
- Order ownership enforcement
    - access denied for non-owners (`403 Forbidden`)
- Order creation:
    - `400 Bad Request` when cart is empty  
      (`EmptyCartExample.json`)
    - `201 Created` when cart is valid  
      (`ValidCartExample.json`)

### Running Tests

To execute the test suite, run:

`mvn test`

## Project Structure

**pl.speedster.training.food**

- **api** – OpenAPI-generated API interfaces
- **model** – OpenAPI-generated DTOs
- **controllers** – REST controllers
- **services** – API-facing services
- **service** – Domain services and exceptions
- **manager** – Business logic managers
- **converter** – DTO ↔ domain mappers
- **domain** – JPA entities and domain objects
- **repository** – Spring Data repositories
- **security** – Spring Security configuration
- **exceptions** – Global exception handling


## Security

The application uses **Spring Security** with **form-based authentication** (session cookies).

- All endpoints under `/api/**` require authentication.
- Unauthenticated access to `/api/**` is handled by a custom authentication entry point and returns:
    - `401 Unauthorized` with response body: `Missing authentication`
- Authorization is additionally enforced at the application layer:
    - A customer can access only their own orders.
    - Attempt to access another customer’s order results in `403 Forbidden`.

Development conveniences:
- H2 console is excluded from security filters:
    - `/h2-console/**`, `/error`
- CSRF protection is disabled to simplify REST API testing during development.

---

## Future Improvements / Next Steps

The current implementation intentionally focuses on correctness, clarity, and testability.  
Below are natural next steps to evolve the project toward production-grade readiness:

### Security hardening
- Replace `NoOpPasswordEncoder` with `BCryptPasswordEncoder` and store hashed passwords.
- Re-enable and properly configure CSRF protection for browser-based sessions.
- Explicitly define authorization rules for public endpoints (e.g. `/`, health checks, OpenAPI docs if exposed).
- Enforce HTTPS and secure cookie flags (`Secure`, `HttpOnly`, `SameSite`) in production.

### API & architecture
- Introduce method-level authorization (`@PreAuthorize`) for ownership checks as an alternative to manual validation.
- Consider separating API DTOs from OpenAPI-generated models if the domain grows more complex.
- Add pagination and sorting for food and order listings.

### Observability & operations
- Add Spring Boot Actuator with secured health and metrics endpoints.
- Integrate structured logging and correlation IDs for request tracing.
- Improve exception responses with a standardized error payload.

### Persistence & data consistency
- Add optimistic locking (`@Version`) for entities such as `Customer` or `Order`.
- Introduce database constraints and indexes aligned with access patterns.
- Consider moving cart handling to a persistent or distributed store if scaling is required.

### Testing
- Add negative-path integration tests (invalid payloads, boundary balances).
- Introduce repository-level tests with Testcontainers.
- Add performance tests for order creation and concurrent access scenarios.

---

## Project Status

This project is considered **feature-complete for its current scope** and demonstrates:
- OpenAPI-first design
- Layered architecture
- Explicit domain logic
- Ownership-based authorization
- Integration testing with Spring Security

The listed improvements represent deliberate design choices left for future iterations rather than unresolved defects.