# 🔄 Saga Pattern Microservices (AffableBean E-Commerce)

<p align="left">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 25" />
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 4.1.0" />
  <img src="https://img.shields.io/badge/Spring%20Cloud-2025.1.2-6DB33F?style=flat-square&logo=spring&logoColor=white" alt="Spring Cloud" />
  <img src="https://img.shields.io/badge/RabbitMQ-AMQP-FF6600?style=flat-square&logo=rabbitmq&logoColor=white" alt="RabbitMQ" />
  <img src="https://img.shields.io/badge/Redis-Cart%20Cache-DC382D?style=flat-square&logo=redis&logoColor=white" alt="Redis" />
  <img src="https://img.shields.io/badge/MySQL-Database%20per%20Service-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL" />
</p>

An event-driven **Microservices E-Commerce Platform** demonstrating distributed transaction management with the **Saga Pattern** (Choreography & Compensating Transactions) using **Spring Boot**, **Spring Cloud**, **RabbitMQ**, **Redis**, **JWT Security**, and **MySQL**.

---

## 🏗️ System Architecture

```mermaid
flowchart TB
    Client["Web Browser / API Client"] --> Gateway["saga-gateway (Port 8080)"]

    subgraph Discovery["Service Discovery"]
        Eureka["saga-eureka-server (Port 8083)"]
    end

    Gateway -->|/api/ui/products/**| UI["saga-affablebean-ui (Thymeleaf + Redis Cart)"]
    Gateway -->|/api/backend/**| Catalog["saga-affablebean-backend (Products & Categories)"]
    Gateway -->|/api/auth/** & /api/security/**| Security["saga-security-service (JWT Auth)"]
    Gateway -->|/api/payment/**| Payment["saga-payment-service (Accounts & Payments)"]

    UI <--> Redis[("Redis Cache")]
    UI -. REST Client .-> Catalog

    subgraph SagaFlow["Event-Driven Saga via RabbitMQ"]
        MQ(("RabbitMQ Broker"))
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

---

## 🔁 Saga Transaction & Compensation Flow

When a customer checks out their cart, the distributed transaction spans **Order → Inventory → Payment** asynchronously through **RabbitMQ**, automatically rolling back stock and order state if payment or inventory fails:

```mermaid
sequenceDiagram
    participant UI as saga-affablebean-ui
    participant MQ as RabbitMQ
    participant Order as saga-orderservice
    participant Inv as saga-inventory
    participant Pay as saga-payment-service

    UI->>MQ: Publish OrderCreateDto
    MQ->>Order: Consume & Create Order
    Order->>MQ: Publish InventoryTransactionDto
    MQ->>Inv: Reserve Stock & Log Transaction

    alt Sufficient Stock
        Inv->>MQ: Publish PaymentTransactionDto
        MQ->>Pay: Deduct Account Balance
        alt Payment Succeeds
            Pay->>MQ: Publish Payment Success Event
            MQ->>UI: Update Order Confirmation
        else Insufficient Balance (Compensation)
            Pay->>MQ: Publish Payment Failure / Rollback Event
            MQ->>Inv: Compensate & Restore Reserved Stock
            MQ->>Order: Cancel / Mark Order Failed
            MQ->>UI: Notify Order Failed
        end
    else Insufficient Stock (Compensation)
        Inv->>MQ: Publish InventoryFailDto
        MQ->>Order: Cancel / Mark Order Failed
        MQ->>UI: Notify Out-of-Stock Failure
    end
```

---

## 🧩 Microservices Overview

| Service | Port | Database / Store | Responsibility |
| :--- | :---: | :--- | :--- |
| **`saga-eureka-server`** | `8083` | — | Netflix Eureka Service Discovery Registry |
| **`saga-gateway`** | `8080` | — | Spring Cloud API Gateway (WebMVC) & load-balanced routing |
| **`saga-security-service`** | Dynamic (`0`) | MySQL (`bootcamp17_cas`) | User registration, login, roles, and JWT token provider |
| **`saga-affablebean-backend`** | Dynamic (`0`) | MySQL (`bootcamp17_affablebean_backend`) | Product & Category catalog REST API |
| **`saga-affablebean-ui`** | Dynamic (`0`) | MySQL (`bootcamp17_affablebean_ui`) + Redis | Thymeleaf storefront UI, Redis-backed shopping cart, Saga trigger & status listener |
| **`saga-orderservice`** | Dynamic (`0`) | MySQL (`saga_affable_bean_order`) | Order creation, order status lifecycle, and RabbitMQ Saga coordination |
| **`saga-inventory`** | Dynamic (`0`) | MySQL (`bootcamp17_affable_bean_inventory`) | Stock reservation, transaction logging, and compensating stock restoration |
| **`saga-payment-service`** | Dynamic (`0`) | MySQL (`bootcamp17_saga_payment`) | JWT-protected account balances, payment execution, and failure compensation |

---

## 🌐 API Gateway Routes (`http://localhost:8080`)

| Route Pattern | Target Service |
| :--- | :--- |
| `/api/ui/products/**`, `/css/**`, `/images/**` | `SAGA-AFFABLEBEAN-UI` |
| `/api/backend/**` | `SAGA-AFFABLEBEAN-BACKEND` |
| `/api/auth/**`, `/api/security/**` | `SAGA-SECURITY-SERVICE` |
| `/api/payment/**` | `SAGA-PAYMENT-SERVICE` |

---

## 🚀 Getting Started

### Prerequisites
- **Java 25** & **Maven 3.9+**
- **MySQL 8+** (running on `localhost:3306`)
- **RabbitMQ** (running on default AMQP port `5672`)
- **Redis** (running on `localhost:6379`)

### Recommended Startup Order

1. **Infrastructure**: Start **MySQL**, **RabbitMQ**, and **Redis**.
2. **Service Registry**:
   ```bash
   cd saga-eureka-server && ./mvnw spring-boot:run
   ```
   Verify Eureka dashboard at `http://localhost:8083`.
3. **Gateway & Security**:
   ```bash
   cd saga-gateway && ./mvnw spring-boot:run
   cd saga-security-service && ./mvnw spring-boot:run
   ```
4. **Core Business Services**:
   ```bash
   cd saga-affablebean-backend && ./mvnw spring-boot:run
   cd saga-inventory && ./mvnw spring-boot:run
   cd saga-payment-service && ./mvnw spring-boot:run
   cd saga-orderservice && ./mvnw spring-boot:run
   ```
5. **Storefront UI**:
   ```bash
   cd saga-affablebean-ui && ./mvnw spring-boot:run
   ```

---

## 🛠️ Tech Stack

- **Core**: Java 25, Spring Boot 4.1.0, Spring Cloud 2025.1.2
- **Microservices**: Spring Cloud Gateway (WebMVC), Netflix Eureka
- **Messaging & Caching**: Spring AMQP (RabbitMQ), Spring Data Redis
- **Security**: Spring Security, JWT Authentication
- **Persistence**: Spring Data JPA, Hibernate, MySQL (Database-per-Service)
- **UI**: Thymeleaf
