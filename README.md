# Enterprise Interview Platform (Production-Grade Spring Boot Project)

This repository contains a production-style, enterprise-level Java/Spring project tailored for senior (7+ years) interview preparation.

## Business Use Case
Order Management + Payment Processing platform for an e-commerce company.

## Services
- `order-service`: Core domain service implementing security, CRUD, dynamic query, caching, rate limiting, Kafka, file handling, async, scheduling, and observability.
- `payment-service`: External payment microservice.
- `api-gateway`: Reverse proxy/API Gateway entrypoint.
- `nginx`: Server-side load balancer across multiple `order-service` instances.

## Tech Stack
- Java 8
- Spring Boot 2.7.x
- Spring Security (JWT, refresh token, RBAC, method security)
- Spring Data JPA + Hibernate
- PostgreSQL
- Redis
- Kafka
- Resilience4j
- Maven
- JUnit 5 + Mockito + MockMvc + Testcontainers
- Docker + Docker Compose
- Prometheus + Grafana + Actuator + Micrometer

## Quick Start
```bash
mvn -q -DskipTests clean package
docker compose up --build
```

## Manual Start (No Docker)
Prerequisites:
- Java 8
- Maven
- Oracle on `localhost:1521` with service `orclpdb1`
- Redis on `localhost:6379`
- Kafka on `localhost:9092`

Set DB environment:
```bash
export DB_PASSWORD=OracleHomeUser1
export DB_USERNAME=SYS
export DB_ROLE=SYSDBA
```

Run services in separate terminals:
```bash
mvn -pl eureka-server spring-boot:run -Dspring-boot.run.profiles=local
mvn -pl payment-service spring-boot:run -Dspring-boot.run.profiles=local
mvn -pl order-service spring-boot:run -Dspring-boot.run.profiles=local
mvn -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=local
```

Use Postman against:
- `http://localhost:8080`

## Start Here (Single Learning Document)
- `docs/00_End_to_End_Flow_Guide.md`

## Service Ports
- Gateway: `8080`
- Order Service Instance 1: `8081`
- Order Service Instance 2: `8083`
- Payment Service: `8082`
- NGINX LB: `8090`
- Prometheus: `9090`
- Grafana: `3000`

## Default Credentials
- username: `admin`
- password: `Admin@123`

## API Versioning
- V1: `/api/v1/**`
- V2 example: `/api/v2/orders/{id}`

## Key API Examples
### Login
`POST /api/v1/auth/login`
```json
{
  "username": "admin",
  "password": "Admin@123"
}
```

### Create Order
`POST /api/v1/orders`
```json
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

### Search Orders
`GET /api/v1/orders?page=0&size=20&sortBy=id&direction=DESC&customer=john&status=CREATED&minTotal=10&maxTotal=5000`

## Folder Structure
```text
enterprise-interview-platform/
  api-gateway/
  order-service/
  payment-service/
  infra/
    nginx/
    postman/
    prometheus.yml
  docs/
  docker-compose.yml
  README.md
```

## Postman Collection
`infra/postman/Enterprise-Interview-Platform.postman_collection.json`

## Architecture Diagram
```mermaid
flowchart LR
  C[Client] --> G[API Gateway :8080]
  G --> O1[Order Service :8081]
  G --> O2[Order Service :8083]
  O1 --> P[Payment Service :8082]
  O2 --> P
  O1 --> R[(Redis)]
  O2 --> R
  O1 --> K[(Kafka)]
  O2 --> K
  O1 --> DB[(PostgreSQL)]
  O2 --> DB
  N[NGINX :8090] --> O1
  N --> O2
```

## System Design Concepts Demonstrated
- API gateway and reverse proxy
- Client-side and server-side load balancing
- Stateless APIs and JWT
- Cache aside with Redis
- Message queue with Kafka
- Horizontal scaling with multiple service instances
- Connection pooling via HikariCP
