# End-to-End Flow Guide (Single Learning Document)

This is the one document to understand how this application works from startup to request processing, persistence, external calls, and observability.

This guide is focused on manual local startup (no Docker).

## 1. What You Are Building

This project simulates an enterprise e-commerce backend with:
- API Gateway
- Order Service (core business service)
- Payment Service (external dependency)
- Oracle, Redis, Kafka
- Postman-based API testing

## 2. Runtime Topology

```mermaid
flowchart LR
  C[Postman/Client] --> GW[API Gateway :8080]

  GW --> O[Order Service :8081]

  O --> DB[(Oracle)]

  O --> R[(Redis)]

  O --> K[(Kafka)]

  O --> P[Payment Service :8082]
```

## 3. Prerequisites (Manual Run)

Install and start locally:
1. Java 8
2. Maven
3. Oracle (running on localhost:1521, service name: orclpdb1)
4. Redis (running on localhost:6379)
5. Kafka (running on localhost:9092)

## 4. Entry Points and Ports

- Gateway: `http://localhost:8080`
- Order service: `8081`
- Payment service: `8082`

Gateway routing is configured in:
- `api-gateway/src/main/resources/application.properties`

## 4A. Oracle Local Setup (Learning Mode)

Use these datasource properties in your local profile or environment-backed configuration:

```properties
spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/orclpdb1
spring.datasource.username=SYS
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver
spring.datasource.hikari.data-source-properties.internal_logon=SYSDBA
```

If you want to quickly test with a direct value (not recommended for committed files):

```properties
spring.datasource.password=OracleHomeUser1
```

Set environment variable before run:

```bash
export DB_PASSWORD=OracleHomeUser1
export DB_USERNAME=SYS
export DB_ROLE=SYSDBA
```

Important Oracle notes:
- Local profile files are available for manual run:
  - `order-service/src/main/resources/application-local.properties`
  - `payment-service/src/main/resources/application-local.properties`
  - `api-gateway/src/main/resources/application-local.properties`
- Oracle seed SQL is available:
  - `order-service/src/main/resources/data-oracle.sql`
- Local datasource defaults are configured for your Oracle connection:
  - Host: `localhost`
  - Port: `1521`
  - Service name: `orclpdb1`
  - Username: `SYS`
  - Role: `SYSDBA`
- Keep secrets out of git-tracked config files.

## 4B. Start Applications Manually (No Docker)

Run each service in a separate terminal from project root:

Terminal 1:

```bash
mvn -pl eureka-server spring-boot:run -Dspring-boot.run.profiles=local
```

Terminal 2:

```bash
export DB_PASSWORD=OracleHomeUser1
export DB_USERNAME=SYS
export DB_ROLE=SYSDBA
mvn -pl payment-service spring-boot:run -Dspring-boot.run.profiles=local
```

Terminal 3:

```bash
export DB_PASSWORD=OracleHomeUser1
export DB_USERNAME=SYS
export DB_ROLE=SYSDBA
mvn -pl order-service spring-boot:run -Dspring-boot.run.profiles=local
```

Terminal 4:

```bash
mvn -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=local
```

Health checks:

```bash
curl http://localhost:8761
curl http://localhost:8082/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8080/actuator/health
```

## 5. Authentication and Authorization Flow

Default user is seeded by SQL:
- username: `admin`
- password: `Admin@123`

Auth endpoints:
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`

Login flow:
1. `AuthController` accepts credentials.
2. `AuthServiceImpl` authenticates using Spring AuthenticationManager.
3. `JwtService` creates access token + refresh token.
4. Refresh token is stored in `refresh_tokens` table.
5. Tokens are returned to client.

On protected API calls:
1. `JwtAuthenticationFilter` reads `Authorization: Bearer <token>`.
2. Token is validated.
3. Security context is populated with user + roles.
4. Access control is enforced by URL rules and `@PreAuthorize`.

## 6. End-to-End Request Lifecycle (Create Order)

### Request path

```mermaid
sequenceDiagram
  participant Client
  participant Gateway
  participant RateLimit as RateLimitFilter
  participant Security as JWT Filter
  participant Controller as OrderControllerV1
  participant Service as OrderServiceImpl
  participant DB as Oracle
  participant Kafka as orders.events
  participant Payment as Payment Service

  Client->>Gateway: POST /api/v1/orders
  Gateway->>RateLimit: forward request
  RateLimit->>Security: allowed?
  Security->>Controller: authenticated user
  Controller->>Service: create(request)
  Service->>DB: save purchase_orders + order_items
  Service->>Kafka: publish ORDER_CREATED
  Service-->>Controller: OrderResponse
  Controller-->>Gateway: 200 OK
  Gateway-->>Client: response

  Client->>Gateway: POST /api/v1/orders/{id}/pay?channel=FEIGN
  Gateway->>Controller: pay(id, channel)
  Controller->>Service: pay()
  Service->>Payment: charge
  Payment->>DB: save payment transaction
  Payment-->>Service: APPROVED:orderNumber
  Service-->>Client: payment result
```

### What runs in order-service before controller logic

1. `CorrelationIdFilter`:
- creates/propagates `X-Correlation-Id`
- stores it in MDC for logging

2. `RateLimitFilter`:
- applies in-memory Bucket4j limits by user and IP
- returns `429` if limit exceeded

3. `JwtAuthenticationFilter`:
- validates JWT and sets Spring Security context

4. `RequestLoggingInterceptor`:
- logs incoming and completed request details

5. `ApiRequestBodyAdvice` / `ApiResponseBodyAdvice`:
- debug-level hooks around body read/write

## 7. Business Logic and Persistence Model

Core tables:
- `user_accounts`
- `user_roles`
- `refresh_tokens`
- `purchase_orders`
- `order_items`

Order creation logic (`OrderServiceImpl.create`):
1. Build `PurchaseOrder` with generated `orderNumber`.
2. Convert request items into `OrderItem` entities.
3. Compute `totalAmount`.
4. Save order and items in one transaction.
5. Publish `ORDER_CREATED` event to Kafka topic `orders.events`.
6. Return mapped response DTO.

Caching:
- `@Cacheable` on get-by-id
- `@CachePut` on create/update
- `@CacheEvict` on delete
- Redis is configured as cache backing store

## 8. Payment Invocation Strategies

Order service supports three outbound styles:
- `RestTemplatePaymentStrategy`
- `WebClientPaymentStrategy`
- `FeignPaymentStrategy`

`/api/v1/orders/{id}/pay?channel=...` selects strategy at runtime.

Resilience on payment calls (`PaymentClientServiceImpl`):
- Circuit Breaker
- Retry
- Bulkhead
- TimeLimiter (async path)
- Fallback response when payment service is unavailable

## 9. Kafka Event Flow

Producer:
- `OrderEventPublisher.publishOrderCreated()` sends map payload to `orders.events`.

Consumer:
- `OrderEventConsumer` listens on `orders.events`.
- Uses in-memory de-dup set by `eventId`.
- On consume failure, publishes to `orders.events.dlq`.

## 10. API Walkthrough (Minimal End-to-End Learning Path)

### Step 1: Login

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@123"
}
```

Save `accessToken` from response.

Use base URL:

```text
http://localhost:8080
```

### Step 2: Create an order

```http
POST /api/v1/orders
Authorization: Bearer <accessToken>
Content-Type: application/json

{
  "customerName": "John Doe",
  "items": [
    {
      "sku": "SKU-1",
      "productName": "Laptop",
      "quantity": 1,
      "unitPrice": 1200.00
    }
  ]
}
```

### Step 3: Fetch the order

```http
GET /api/v1/orders/{id}
Authorization: Bearer <accessToken>
```

### Step 4: Trigger payment

```http
POST /api/v1/orders/{id}/pay?channel=FEIGN
Authorization: Bearer <accessToken>
```

### Step 5: Search orders with filters

```http
GET /api/v1/orders?page=0&size=20&sortBy=id&direction=DESC&customer=john&status=CREATED&minTotal=10&maxTotal=5000
Authorization: Bearer <accessToken>
```

## 11. Error Handling

`GlobalExceptionHandler` returns structured API errors for:
- Not found
- Bad request
- Validation failures
- Unhandled exceptions

Rate limit failures return HTTP `429` with `Rate limit exceeded`.

## 12. Observability and Operations

- Correlation ID in logs: `X-Correlation-Id`
- Actuator metrics exposed for Prometheus scrape
- API Gateway has circuit breaker fallback route for orders

## 13. Where to Read Code (If You Want to Go Deeper)

Start here in this exact order:
1. `api-gateway/src/main/resources/application.properties`
2. `order-service/src/main/java/com/enterprise/order/config/SecurityConfig.java`
3. `order-service/src/main/java/com/enterprise/order/security/JwtAuthenticationFilter.java`
4. `order-service/src/main/java/com/enterprise/order/controller/AuthController.java`
5. `order-service/src/main/java/com/enterprise/order/service/impl/AuthServiceImpl.java`
6. `order-service/src/main/java/com/enterprise/order/controller/OrderControllerV1.java`
7. `order-service/src/main/java/com/enterprise/order/service/impl/OrderServiceImpl.java`
8. `order-service/src/main/java/com/enterprise/order/service/impl/PaymentClientServiceImpl.java`
9. `payment-service/src/main/java/com/enterprise/payment/controller/PaymentController.java`
10. `order-service/src/main/java/com/enterprise/order/kafka/OrderEventPublisher.java`
11. `order-service/src/main/java/com/enterprise/order/kafka/OrderEventConsumer.java`
12. `order-service/src/main/java/com/enterprise/order/controller/GlobalExceptionHandler.java`

## 14. One-Line Mental Model

A client authenticates through JWT, sends requests via Gateway to order-service, order-service enforces rate limits/security, executes transactional order logic on Oracle, caches reads in Redis, emits Kafka events, optionally calls payment-service with resilience, and exposes metrics/logs for production monitoring.
