# 🛍️ E-commerce Microservices Platform

> **Status**: ✅ Case Study & Production-Grade Reference — Java 17 · Spring Boot 3.5 · Clean Architecture · DDD · TDD · CI/CD

[![Static OpenAPI Docs](https://img.shields.io/badge/OpenAPI%203.0-Static%20Swagger%20UI-38bdf8?style=for-the-badge&logo=swagger&logoColor=white)](https://lucasgrf.github.io/ecommerce-microservices/)
[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot 3.5](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](infrastructure/docker/docker-compose.yml)

A scalable, polyglot e-commerce backend built with **5 Java 17 / Spring Boot 3.5 microservices**, **Spring Cloud Gateway**, **Clean Architecture**, **Domain-Driven Design (DDD)**, **Resilience4j**, and **event-driven messaging via RabbitMQ**.

👉 **[Explore the Static OpenAPI 3.0 / Swagger UI Portal (GitHub Pages)](https://lucasgrf.github.io/ecommerce-microservices/)** — inspect every endpoint, schema, and RabbitMQ event contract without spinning up containers.

---

## 🏗️ Architecture Overview

![E-commerce Microservices Architecture Blueprint](docs/assets/microservices.svg)

### Services & Domain Boundaries

| Service | Port | Persistence / Infra | Core Responsibilities |
|---------|------|---------------------|----------------------|
| **`api-gateway`** | `:8080` | Spring Cloud Gateway (WebFlux) | Single ingress, HS256 JWT validation (`JwtAuthenticationGatewayFilterFactory`), Zero-Trust header injection (`X-User-Id`, `X-User-Roles`) |
| **`user-service`** | `:8081` | PostgreSQL 15 | User registration, BCrypt authentication, JWT issuance, authenticated profile management (`/api/v1/auth/**`, `/api/v1/user/**`) |
| **`product-service`** | `:8082` | PostgreSQL 15 + Redis 7 (`@Cacheable`) | Product & category CRUD, dynamic criteria search, Redis cache (`products` 15m / `categories` 1h), atomic internal stock reserve/release |
| **`order-service`** | `:8084` | MongoDB 6 + Redis 7 + RabbitMQ | Redis shopping cart (TTL 7d), MongoDB orders with GoF **State Pattern** (`PENDING_PAYMENT → PAID → SHIPPED → DELIVERED / CANCELLED`), OpenFeign + **Resilience4j** (CircuitBreaker, Retry, TimeLimiter), Mercado Pago Checkout Pro & IPN webhook, Melhor Envio shipping quotes |
| **`notification-service`** | `:8083` | RabbitMQ + Thymeleaf + SMTP/MailHog | Stateless async worker consuming `order.created.queue` and dispatching HTML confirmation emails (`order-confirmation.html`) |

### RabbitMQ Event Topology

- **Exchange:** `order.exchange` (`DirectExchange`)
- **Routing Key:** `order.created`
- **Durable Queue:** `order.created.queue`
- **Flow:** `order-service` (`RabbitOrderEventPublisher`) → `order.exchange` → `order.created.queue` → `notification-service` (`OrderEventConsumer`) → SMTP / MailHog (`:1025` / Web UI `:8025`)

---

## 🎬 End-to-End Demo (Docker Compose)

> **Recording tip:** After running the local stack below and recording a 30–60s walkthrough (`docker compose ps` → API Gateway checkout → RabbitMQ queue → `notification-service` logs / MailHog), place the optimized GIF at `docs/assets/demo.gif` and embed it here:
> `![End-to-End Docker Compose Demo](docs/assets/demo.gif)`

### Full Stack Quick Start (All 5 Microservices + Infrastructure)

```bash
# 1. Configure local environment defaults
cp .env.example .env

# 2. Build and start all 5 Java microservices + Postgres, MongoDB, Redis, RabbitMQ, MailHog
docker compose -f infrastructure/docker/docker-compose.yml up -d --build

# 3. Verify all containers report (healthy)
docker compose -f infrastructure/docker/docker-compose.yml ps
```

*(Prefer running Java services from your IDE? Start only the infrastructure containers with `docker compose -f infrastructure/docker/docker-compose.yml up -d postgres mongodb rabbitmq redis mailhog` and run `./mvnw spring-boot:run` per service.)*

### Verify Health Across the Platform

```bash
curl http://localhost:8080/actuator/health   # API Gateway
curl http://localhost:8081/actuator/health   # User Service
curl http://localhost:8082/actuator/health   # Product Service
curl http://localhost:8083/actuator/health   # Notification Service
curl http://localhost:8084/actuator/health   # Order Service
```

---

## 🔗 API Documentation (Static OpenAPI 3.0 & Local Swagger UI)

### Public Static Docs (Zero-Server Cost · GitHub Pages)
- **Interactive Swagger UI Portal:** https://lucasgrf.github.io/ecommerce-microservices/
- **OpenAPI 3.0 Specs in repo:**
  - [`docs/openapi/user-service.json`](docs/openapi/user-service.json)
  - [`docs/openapi/product-service.json`](docs/openapi/product-service.json)
  - [`docs/openapi/order-service.json`](docs/openapi/order-service.json)
  - [`docs/openapi/notification-service.json`](docs/openapi/notification-service.json)

### Live Local Swagger UI (When Running via Docker Compose)

| Service | Swagger UI | OpenAPI JSON |
|---------|-----------|--------------|
| **User Service** | http://localhost:8081/swagger-ui.html | http://localhost:8081/api-docs |
| **Product Service** | http://localhost:8082/swagger-ui.html | http://localhost:8082/api-docs |
| **Order Service** | http://localhost:8084/swagger-ui.html | http://localhost:8084/api-docs |
| **Notification Service** | http://localhost:8083/swagger-ui.html | http://localhost:8083/api-docs |

---

## 🚀 Technology Stack

| Category | Technology |
|----------|-----------|
| **Language & Runtime** | Java 17 (Eclipse Temurin) |
| **Framework** | Spring Boot 3.5.x, Spring Cloud 2025.0.x |
| **API Gateway** | Spring Cloud Gateway (Reactive WebFlux) |
| **Databases** | PostgreSQL 15, MongoDB 6 |
| **Cache & Cart** | Redis 7.2 (AOF persistence, `@Cacheable` + Cart TTL) |
| **Messaging** | RabbitMQ 3.11 (AMQP Direct Exchange) |
| **Resilience** | Resilience4j (Circuit Breaker, Retry, TimeLimiter) |
| **Observability** | Spring Actuator, Micrometer, Prometheus |
| **API Docs** | SpringDoc OpenAPI 3 + Static GitHub Pages Portal |
| **Security** | JWT (JJWT HS256), Zero-Trust Gateway header auth, `@PreAuthorize` |
| **Testing** | JUnit 5, Mockito, Testcontainers (PostgreSQL, MongoDB, RabbitMQ) |
| **CI/CD** | GitHub Actions (`ci.yml`, `cd.yml`, `pages.yml`), Docker Multi-Stage |
| **External APIs** | Mercado Pago Checkout Pro & IPN Webhook, Melhor Envio Shipping |

---

## 📂 Project Structure

```text
ecommerce-microservices/
├── api-gateway/                  # Spring Cloud Gateway: JWT auth & routing (:8080)
├── user-service/                 # Identity, JWT issuance, profile (:8081)
├── product-service/              # Catalog, categories, stock + Redis cache (:8082)
├── notification-service/         # RabbitMQ consumer + Thymeleaf HTML email (:8083)
├── order-service/                # Redis cart, MongoDB orders, payments, shipping (:8084)
├── infrastructure/docker/
│   ├── docker-compose.yml        # Full local stack (5 services + infra + healthchecks)
│   └── docker-compose.prod.yml   # Production deployment compose
├── docs/
│   ├── assets/microservices.svg  # Updated architecture blueprint SVG
│   ├── openapi/                  # Static OpenAPI 3.0 specs + GitHub Pages Swagger UI
│   ├── KANBAN.md                 # Sprint progress & production hardening log
│   └── SPRINTS.md                # Delivery roadmap
└── .github/workflows/
    ├── ci.yml                    # Maven build + JUnit/Testcontainers verification
    ├── cd.yml                    # Docker build/push + EC2 deployment
    └── pages.yml                 # Auto-deploy static OpenAPI portal to GitHub Pages
```

Each service adheres strictly to **Clean Architecture**:

```text
src/main/java/com/lucasgrf/{service}/
├── domain/           # Pure Java Entities, Value Objects, State Pattern, Repository interfaces
├── application/      # Use Cases, DTOs, Application Ports
├── infrastructure/   # JPA / MongoDB / Redis / Feign / RabbitMQ / Security adapters
└── presentation/     # REST Controllers, Request/Response DTOs, Exception Handlers
```

---

## 📊 Observability & Developer Tools

- **Spring Actuator Endpoints (all 5 services):** `/actuator/health`, `/actuator/info`, `/actuator/metrics`, `/actuator/prometheus`
- **Circuit Breaker Health:** Exposed under `order-service` `/actuator/health` (`productService` and `shippingService` instances)
- **RabbitMQ Management UI:** http://localhost:15672 (`guest` / `guest`)
- **MailHog Web Inbox:** http://localhost:8025 (captures rendered HTML order confirmation emails)

---

## 🧪 Running Tests

```bash
# Unit + Testcontainers integration tests for a single service
cd product-service && ./mvnw clean verify

# Run across all 5 services
for service in api-gateway user-service product-service order-service notification-service; do
  (cd "$service" && ./mvnw clean verify)
done
```

---

## 📚 Additional Documentation

- [📋 Kanban Board](docs/KANBAN.md) — Sprint progress and production hardening log
- [🗓️ Sprints Roadmap](docs/SPRINTS.md) — Iterative delivery roadmap
- [📝 Implementation Plan](docs/ECOMMERCE_IMPLEMENTATION_PLAN.md) — Detailed architecture guide

---

*Developed by **Lucas** — Clean Architecture · DDD · TDD · Java 17 / Spring Boot*