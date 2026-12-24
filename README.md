# Saga Pattern Microservices (AffableBean)

Event-driven e-commerce microservices system built with Spring Boot 4, Spring Cloud, RabbitMQ, Redis, JWT authentication, and MySQL (database-per-service).

Checkout transactions span `saga-orderservice`, `saga-inventory`, and `saga-payment-service` asynchronously via RabbitMQ, with compensating rollbacks when inventory reservation or payment deduction fails.

## Architecture

```mermaid
flowchart TB
    Client["Client"] --> Gateway["saga-gateway (8080)"]

    subgraph Discovery["Service Discovery"]
        Eureka["saga-eureka-server (8083)"]
    end

    Gateway -->|/api/ui/products/**| UI["saga-affablebean-ui (Thymeleaf + Redis)"]
    Gateway -->|/api/backend/**| Catalog["saga-affablebean-backend"]
    Gateway -->|/api/auth/**, /api/security/**| Security["saga-security-service (JWT)"]
    Gateway -->|/api/payment/**| Payment["saga-payment-service"]

    UI <--> Redis[("Redis")]
    UI -. REST .-> Catalog

    subgraph Saga["RabbitMQ Event Bus"]
        MQ(("RabbitMQ"))
        Order["saga-orderservice"]
        Inventory["saga-inventory"]
    end

    UI <--> MQ
    Order <--> MQ
    Inventory <--> MQ
    Payment <--> MQ

    UI --- DB1[("MySQL: ui")]
    Catalog --- DB2[("MySQL: backend")]
    Security --- DB3[("MySQL: cas")]
    Order --- DB4[("MySQL: order")]
    Inventory --- DB5[("MySQL: inventory")]
    Payment --- DB6[("MySQL: payment")]

    Gateway -.-> Eureka
    UI -.-> Eureka
    Catalog -.-> Eureka
    Security -.-> Eureka
    Order -.-> Eureka
    Inventory -.-> Eureka
    Payment -.-> Eureka
```

## Saga Flow & Rollback

```mermaid
sequenceDiagram
    participant UI as saga-affablebean-ui
    participant MQ as RabbitMQ
    participant Order as saga-orderservice
    participant Inv as saga-inventory
    participant Pay as saga-payment-service

    UI->>MQ: OrderCreateDto
    MQ->>Order: Create order
    Order->>MQ: InventoryTransactionDto
    MQ->>Inv: Reserve stock & write log

    alt Stock available
        Inv->>MQ: PaymentTransactionDto
        MQ->>Pay: Deduct account balance
        alt Payment succeeds
            Pay->>MQ: Payment success event
            MQ->>UI: Confirm order
        else Insufficient balance
            Pay->>MQ: Payment failure event
            MQ->>Inv: Restore reserved stock
            MQ->>Order: Cancel order
            MQ->>UI: Mark order failed
        end
    else Insufficient stock
        Inv->>MQ: InventoryFailDto
        MQ->>Order: Cancel order
        MQ->>UI: Mark order failed
    end
```

## Services

| Service | Port | Data Store | Responsibility |
| :--- | :---: | :--- | :--- |
| `saga-eureka-server` | `8083` | — | Eureka service registry |
| `saga-gateway` | `8080` | — | Spring Cloud Gateway (WebMVC) routing and load balancing |
| `saga-security-service` | Dynamic (`0`) | MySQL (`bootcamp17_cas`) | User accounts, roles, and JWT token issuance |
| `saga-affablebean-backend` | Dynamic (`0`) | MySQL (`bootcamp17_affablebean_backend`) | Product and category catalog API |
| `saga-affablebean-ui` | Dynamic (`0`) | MySQL (`bootcamp17_affablebean_ui`), Redis | Storefront UI, Redis shopping cart, Saga trigger and status listener |
| `saga-orderservice` | Dynamic (`0`) | MySQL (`saga_affable_bean_order`) | Order persistence and Saga event coordination |
| `saga-inventory` | Dynamic (`0`) | MySQL (`bootcamp17_affable_bean_inventory`) | Stock reservation, transaction logs, and stock compensation |
| `saga-payment-service` | Dynamic (`0`) | MySQL (`bootcamp17_saga_payment`) | JWT-secured payment accounts, transactions, and failure rollback |

## Gateway Routes (`http://localhost:8080`)

| Path Predicate | Target Service |
| :--- | :--- |
| `/api/ui/products/**`, `/css/**`, `/images/**` | `SAGA-AFFABLEBEAN-UI` |
| `/api/backend/**` | `SAGA-AFFABLEBEAN-BACKEND` |
| `/api/auth/**`, `/api/security/**` | `SAGA-SECURITY-SERVICE` |
| `/api/payment/**` | `SAGA-PAYMENT-SERVICE` |

## Stack

- Java 25, Spring Boot 4.1.0, Spring Cloud 2025.1.2
- Spring Cloud Gateway (WebMVC), Netflix Eureka
- Spring AMQP (RabbitMQ), Spring Data Redis
- Spring Security (JWT), Spring Data JPA, Hibernate, MySQL
- Thymeleaf

## Running Locally

### Prerequisites
- Java 25 and Maven 3.9+
- MySQL 8+ (`localhost:3306`)
- RabbitMQ (`localhost:5672`)
- Redis (`localhost:6379`)

### Startup Order
1. Start MySQL, RabbitMQ, and Redis.
2. Start the registry:
   ```bash
   cd saga-eureka-server && ./mvnw spring-boot:run
   ```
3. Start gateway and auth:
   ```bash
   cd saga-gateway && ./mvnw spring-boot:run
   cd saga-security-service && ./mvnw spring-boot:run
   ```
4. Start business services:
   ```bash
   cd saga-affablebean-backend && ./mvnw spring-boot:run
   cd saga-inventory && ./mvnw spring-boot:run
   cd saga-payment-service && ./mvnw spring-boot:run
   cd saga-orderservice && ./mvnw spring-boot:run
   ```
5. Start storefront UI:
   ```bash
   cd saga-affablebean-ui && ./mvnw spring-boot:run
   ```
