# Enterprise Platform

![Java 21](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2.4-brightgreen?logo=spring)
![AngularJS](https://img.shields.io/badge/AngularJS-1.8.3-red?logo=angularjs)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![MongoDB](https://img.shields.io/badge/MongoDB-7-green?logo=mongodb)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3-management-orange?logo=rabbitmq)
![JWT](https://img.shields.io/badge/JWT-auth-purple?logo=jsonwebtokens)
![OAuth2](https://img.shields.io/badge/OAuth2-Google-green?logo=google)

---

## Project Overview

A full-stack enterprise modular platform built with a **Spring Boot 3 backend** (Java 21) and an **AngularJS 1.8 frontend**. The platform integrates **PostgreSQL** and **MongoDB** for persistence, **RabbitMQ** for asynchronous messaging, **WebSocket STOMP** for real-time updates, and **JWT + OAuth2** for authentication and authorization.

It provides six functional modules: Identity & Access Management, Access Control, Scheduling, E-Commerce, Management, and ETL. Each module is independently structured yet deployed as a single modular monolith.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Tech Stack](#tech-stack)
- [Backend Modules](#backend-modules)
- [Frontend Modules](#frontend-modules)
- [Permission Model](#permission-model)
- [Authentication Flow](#authentication-flow)
- [Module Access Flow](#module-access-flow)
- [Initial Admin Setup](#initial-admin-setup)
- [Scheduling Real-Time Flow](#scheduling-real-time-flow)
- [E-Commerce Order & Payment Flow](#e-commerce-order--payment-flow)
- [ETL Flow](#etl-flow)
- [RabbitMQ Events](#rabbitmq-events)
- [Database Model Summary](#database-model-summary)
- [AngularJS Routing Summary](#angularjs-routing-summary)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Accessing Services](#accessing-services)
- [Default Credentials](#default-credentials)
- [Running Tests](#running-tests)
- [Example API Payloads](#example-api-payloads)
- [Project Structure](#project-structure)
- [Future Improvements](#future-improvements)
- [License](#license)

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (AngularJS)                      │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌────────────────┐  │
│  │  Auth    │  │  Admin   │  │Scheduling│  │  E-Commerce    │  │
│  │  Module  │  │  Module  │  │  Module  │  │   Module       │  │
│  └──────────┘  └──────────┘  └──────────┘  └────────────────┘  │
│  ┌──────────┐  ┌──────────┐                                     │
│  │Management│  │   ETL    │                                     │
│  │  Module  │  │  Module  │                                     │
│  └──────────┘  └──────────┘                                     │
│         │                    │                    │              │
│    ┌────┴────┐         ┌────┴────┐          ┌────┴────┐        │
│    │  Auth   │         │  HTTP  │          │WebSocket│         │
│    │ Guard   │         │ Client │          │ STOMP   │         │
│    └─────────┘         └────────┘          └─────────┘         │
└──────────────────────────┬──────────────────────────────────────┘
                           │
            ┌──────────────┼──────────────┐
            ▼              ▼              ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Nginx Reverse Proxy                            │
│          /api/* → backend:8080   /ws → backend:8080              │
└─────────────────────────────────────────────────────────────────┘
                           │
┌──────────────────────────┴──────────────────────────────────────┐
│                   Backend (Spring Boot 3)                        │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                  Security Layer                          │   │
│  │  JWT Filter → Access Decision Service → Role/Perm Check │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │
│  │ Identity │ │ Access   │ │Scheduling│ │E-Commerce│           │
│  │ Module   │ │ Control  │ │ Module   │ │ Module   │           │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘           │
│  ┌──────────┐ ┌──────────┐                                      │
│  │Management│ │   ETL    │                                      │
│  │ Module   │ │  Module  │                                      │
│  └──────────┘ └──────────┘                                      │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              Messaging Layer (RabbitMQ)                   │   │
│  │  EventPublisher → Topic Exchange → Queues → DLQ          │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │              Real-Time Layer (WebSocket STOMP)            │   │
│  │  SimpMessagingTemplate → /topic/schedules, /topic/queue  │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐      │
│  │  PostgreSQL  │  │   MongoDB    │  │   Flyway Migr.   │      │
│  │  (JPA/JDBC)  │  │  (Raw ETL)   │  │   (DDL Control)  │      │
│  └──────────────┘  └──────────────┘  └──────────────────┘      │
└─────────────────────────────────────────────────────────────────┘
```

### Backend Architecture

The backend follows a **modular monolith** pattern — each module is a self-contained package with its own domain, application, and interface layers:

- **Domain layer** — entities, value objects, enums, repository interfaces, domain exceptions
- **Application layer** — services, commands, events, event handlers
- **Interface layer** — REST controllers, DTOs, mappers

Common cross-cutting concerns (security, messaging, config, exceptions) live in the `shared` package.

### Frontend Architecture

The frontend is an **AngularJS 1.8** SPA using **UI-Router** for state management:

- **Core module** — auth services, guards, API clients, WebSocket service, interceptors
- **Feature modules** — dashboard, users, admin (modules/permissions/access-rules), scheduling, e-commerce, management, ETL

### Communication Flows

| Channel | Protocol | Purpose |
|---------|----------|---------|
| REST | HTTP/JSON | CRUD operations, authentication |
| WebSocket | STOMP over SockJS | Real-time scheduling updates |
| Async Messaging | RabbitMQ (AMQP) | Domain events, cross-module communication |

---

## Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Runtime |
| Spring Boot | 3.2.4 | Application framework |
| Spring Security | 6.x | Authentication & authorization |
| Spring Data JPA | 3.x | PostgreSQL persistence |
| Spring Data MongoDB | 4.x | MongoDB persistence |
| Spring WebSocket | 6.x | Real-time communication |
| Spring AMQP | 3.x | RabbitMQ messaging |
| Spring Batch | 5.x | ETL job processing |
| Spring OAuth2 Client | 6.x | Google OAuth2 login |
| PostgreSQL | 16 | Primary relational database |
| MongoDB | 7 | Raw ETL payload storage |
| RabbitMQ | 3-management | Async message broker |
| Flyway | 10.x | Database migration |
| JWT (jjwt) | 0.12.5 | Token-based authentication |
| AngularJS | 1.8.3 | Frontend framework |
| UI-Router | 1.0.30 | Frontend routing |
| SockJS | 1.6.1 | WebSocket fallback |
| STOMP.js | 2.3.3 | WebSocket messaging protocol |
| Lombok | 1.18 | Boilerplate reduction |
| Testcontainers | 1.19.7 | Integration testing |
| Nginx | latest | Frontend reverse proxy |
| Maven | 3.9 | Build tool |

---

## Backend Modules

| Module | Responsibility | Database | Real-Time |
|--------|----------------|----------|-----------|
| **Identity** | User registration, authentication, JWT token management | PostgreSQL | No |
| **Access Control** | Roles, permissions, platform modules, access rules | PostgreSQL | No |
| **Scheduling** | Appointments, calendar, resources, waiting queue | PostgreSQL | Yes (WebSocket STOMP) |
| **E-Commerce** | Products, categories, cart, orders, payments, stock | PostgreSQL | No |
| **Management** | Dashboard metrics, audit logs | PostgreSQL | No |
| **ETL** | Job definitions, execution history, weather/finance/products/holidays pipelines | PostgreSQL + MongoDB | No |

---

## Frontend Modules

| Module | Route Prefix | Required Auth | Required Permissions |
|--------|-------------|---------------|---------------------|
| Login | `/login` | No | None |
| Register | `/register` | No | None |
| Dashboard | `/dashboard` | Yes | None (any authenticated) |
| User Management | `/admin/users` | Yes | `USER_READ`, `USER_CREATE`, `USER_UPDATE`, `USER_DISABLE` |
| Module Management | `/admin/modules` | Yes | `MODULE_*` |
| Permission Management | `/admin/permissions` | Yes | `PERMISSION_*` |
| Access Rule Management | `/admin/access-rules` | Yes | `ACCESS_RULE_*` |
| Scheduling Calendar | `/scheduling/calendar` | Yes | `SCHEDULE_READ` |
| Appointments | `/scheduling/appointments` | Yes | `SCHEDULE_*` |
| Waiting Queue | `/scheduling/queue` | Yes | `SCHEDULE_MANAGE_QUEUE` |
| Products | `/ecommerce/products` | Yes | `PRODUCT_*` |
| Cart | `/ecommerce/cart` | Yes | `ORDER_CREATE` |
| Orders | `/ecommerce/orders` | Yes | `ORDER_READ`, `ORDER_CANCEL` |
| Payments | `/ecommerce/payments` | Yes | `PAYMENT_READ`, `PAYMENT_PROCESS` |
| Management Dashboard | `/management/dashboard` | Yes | `MANAGEMENT_READ` |
| Audit Logs | `/management/audit-logs` | Yes | `MANAGEMENT_READ` |
| ETL Jobs | `/etl/jobs` | Yes | `ETL_JOB_*` |

---

## Permission Model

The permission model is a **three-axis access control** system combining modules, permissions, and access rules.

### Hierarchy

```
User
 ├── Roles (e.g., ADMIN, MANAGER, CUSTOMER)
 ├── Direct Permissions (e.g., USER_CREATE, PRODUCT_READ)
 └── Assigned Modules (e.g., IDENTITY, ECOMMERCE)
```

### AccessRule System

Each protected API resource is mapped to an `AccessRule` that defines:

- `moduleCode` — which module owns the resource
- `resource` — URL pattern (e.g., `/api/admin/users/**`)
- `action` — HTTP action type (CREATE, READ, UPDATE, DELETE, RUN, CANCEL, etc.)
- `requiredPermission` — the permission code required to execute the action

### ADMIN Bypass

Users with the `ADMIN` role bypass all permission and module checks. The `AccessDecisionService` grants full access and returns all enabled permissions as effective permissions.

### Access Decision Flow

For every secured request, the `AccessDecisionService` checks:

1. Is the user an ADMIN? → **Grant access**
2. Does the user have the required module assigned? → If not, **deny**
3. Is the module enabled? → If not, **deny**
4. Does an `AccessRule` exist for this resource/action? → If not, **grant** (open endpoint)
5. Is the matching `AccessRule` enabled? → If not, **deny**
6. Does the user have the `requiredPermission` from the rule? → If not, **deny**
7. Is the permission itself enabled? → If not, **deny**

---

## Authentication Flow

### JWT Access + Refresh Token

1. User sends `POST /api/auth/login` with `{ email, password }`
2. Server validates credentials via `AuthenticationManager`
3. `JwtTokenProvider` generates:
   - **Access Token** (default 1 hour) — contains `userId`, `email`, `roles`, `permissions`, `modules` as claims
   - **Refresh Token** (default 24 hours) — persisted in `refresh_tokens` table with expiry
4. Response includes both tokens, token type, expiry, and user info
5. Frontend stores tokens in `localStorage`
6. On 401 response, frontend automatically calls `/api/auth/refresh` with the refresh token
7. Old refresh token is revoked (rotation), new pair is issued

### OAuth2 Google Login

1. User clicks "Login with Google" on the frontend
2. Redirect to backend `/oauth2/authorization/google`
3. Google authenticates and redirects back with authorization code
4. Backend `OAuth2SuccessHandler` creates a JWT pair for the user
5. Redirects to `http://localhost:4200/oauth2/callback?token=...&refreshToken=...`
6. Frontend `oauth2CallbackComponent` stores tokens and navigates to dashboard

### Login Response

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "System Admin",
    "email": "admin@platform.com",
    "enabled": true,
    "roles": ["ADMIN"],
    "permissions": ["USER_CREATE", "PRODUCT_READ", ...],
    "modules": ["IDENTITY", "ACCESS_CONTROL", "SCHEDULING", "ECOMMERCE", "MANAGEMENT", "ETL"],
    "createdAt": "2026-05-23T12:00:00",
    "lastLoginAt": "2026-05-23T12:30:00"
  }
}
```

---

## Module Access Flow

On each authenticated request, the `JwtAuthenticationFilter`:

1. Extracts the JWT from the `Authorization: Bearer <token>` header
2. Validates the token (signature, expiry)
3. Sets the `SecurityContext` with the user's principal (containing roles, permissions, modules)
4. The request reaches the controller endpoint
5. Before business logic, the `AccessDecisionService` performs a **7-step check**:
   - **Step 1**: Is user a member of the ADMIN role? → auto-grant
   - **Step 2**: Is the user assigned to the required module? → check `user_modules` table
   - **Step 3**: Is the module itself enabled?
   - **Step 4**: Look up `AccessRule` by `moduleCode : resource : action`
   - **Step 5**: If rule exists, is it enabled?
   - **Step 6**: Does the user possess the `requiredPermission`?
   - **Step 7**: Is the permission itself enabled?
6. If any check fails, a 403 Forbidden response is returned

---

## Initial Admin Setup

On application startup, `DataInitializer` runs and:

1. Checks if any modules exist in the database → if yes, skips initialization
2. Creates **6 platform modules**: IDENTITY, ACCESS_CONTROL, SCHEDULING, ECOMMERCE, MANAGEMENT, ETL
3. Creates **8 roles**: ADMIN, MANAGER, CUSTOMER, OPERATOR, ETL_OPERATOR, SCHEDULE_MANAGER, CATALOG_MANAGER, ORDER_MANAGER
4. Creates **50+ permissions** mapped to their respective modules
5. Creates **access rules** binding resources (URL patterns) to required permissions
6. Creates the initial admin user from environment variables:

```env
INITIAL_ADMIN_NAME=System Admin
INITIAL_ADMIN_EMAIL=admin@platform.com
INITIAL_ADMIN_PASSWORD=Admin@123456
```

The admin user is assigned **ALL roles, ALL modules, and ALL permissions**.

---

## Scheduling Real-Time Flow

### WebSocket STOMP Topics

| Topic | Purpose |
|-------|---------|
| `/topic/schedules` | General schedule updates |
| `/topic/schedules/{professionalId}` | Professional-specific updates |
| `/topic/queue/{professionalId}` | Waiting queue notifications |

### Connection

- Endpoint: `http://localhost:8080/ws` (SockJS fallback enabled)
- Frontend `WebSocketService` auto-connects and passes JWT in headers
- Automatic reconnection with 5-second delay on disconnect

### Events Published to WebSocket

| Event | Published To | When |
|-------|-------------|------|
| Schedule Created | `/topic/schedules`, `/topic/schedules/{professionalId}` | New appointment created |
| Schedule Updated | `/topic/schedules`, `/topic/schedules/{professionalId}` | Appointment details changed |
| Schedule Cancelled | `/topic/schedules`, `/topic/schedules/{professionalId}` | Appointment cancelled |
| Schedule Confirmed | `/topic/schedules`, `/topic/schedules/{professionalId}` | Appointment confirmed |
| Schedule In Progress | `/topic/schedules`, `/topic/schedules/{professionalId}` | Appointment started |
| Schedule Completed | `/topic/schedules`, `/topic/schedules/{professionalId}` | Appointment finished |
| Schedule No-Show | `/topic/schedules`, `/topic/schedules/{professionalId}` | Patient did not show |
| Waiting Queue Notified | `/topic/queue/{professionalId}` | Next in queue notified |

### Auto-Reconnection

The frontend `WebSocketService` implements automatic reconnection:
- On connection failure, schedules a reconnect after **5000ms**
- All active subscriptions are tracked and re-established on reconnection
- Uses `SockJS` for fallback transports when WebSocket is unavailable

---

## E-Commerce Order & Payment Flow

### Order Creation

1. User adds products to cart (`POST /api/cart/items`)
2. User submits order (`POST /api/orders`)
3. System validates:
   - Cart exists and is not empty
   - All products have sufficient stock
4. Order is created with status `WAITING_PAYMENT`
5. Cart is cleared
6. `OrderCreatedEvent` is published
7. **Simulated payment** is processed immediately

### Simulated Payment

```
paymentApprovalRate default: 0.85 (85%)
```

The `OrderService.simulatePayment()` method:

1. Creates a `Payment` record with `PENDING` status
2. Generates a random `transactionId`
3. Compares `Math.random()` against the configurable `payment.approval-rate`
4. If approved: status → `APPROVED`, order → `PAID`, stock decremented, `StockMovement` recorded, `PaymentApprovedEvent` published
5. If rejected: status → `REJECTED`, order → `PAYMENT_FAILED`, `PaymentRejectedEvent` published

### Stock Management

- On payment approval: stock reduced by order quantity (`OUTBOUND` movement)
- On order cancellation of a paid order: stock increased back (`RETURN` movement)
- `StockMovement` records maintain an audit trail of all inventory changes

### Order Status Lifecycle

```
CREATED → WAITING_PAYMENT → PAID → (future: SHIPPED → DELIVERED)
                          ↘ PAYMENT_FAILED
CREATED/WAITING_PAYMENT/PAID → CANCELLED (with stock restitution if paid)
```

---

## ETL Flow

### Spring Batch Jobs

The ETL module defines job definitions with source types. Currently uses **mock data** that simulates external API consumption.

### Source Types

| Source Type | Data Generated | Target Table | Validation |
|-------------|---------------|--------------|------------|
| WEATHER | Random city, temperature, humidity, description | `etl_weather_records` | City required |
| FINANCE | Random stock symbol, price, change, volume | `etl_finance_records` | Symbol required |
| PRODUCTS | External product ID, name, price, category | `etl_product_records` | External ID + name required |
| HOLIDAYS | Holiday date, name, country | `etl_holiday_records` | Name required |

### Job Execution Flow

1. `POST /api/etl/jobs/definitions/{id}/execute` triggers a job
2. Creates `EtlJobExecution` with status `STARTED`
3. Publishes `EtlJobStartedEvent`
4. Status changes to `PROCESSING`
5. Raw data is generated and stored in **MongoDB** (`RawEtlPayload`)
6. Each record is validated and transformed:
   - Valid records → stored in PostgreSQL (module-specific table)
   - Invalid records → stored in `etl_invalid_records`
7. Status updated to `COMPLETED` or `FAILED`
8. Publishes `EtlJobCompletedEvent`

### Dual Database Storage

- **MongoDB**: Stores the complete raw payload (`RawEtlPayload`) for traceability
- **PostgreSQL**: Stores validated, structured records in typed tables

---

## RabbitMQ Events

### Exchange / Queue Topology

```
platform.events (Topic Exchange)
  │
  ├── routing key "user.*"       → q.users       → DLX → q.users.dlq
  ├── routing key "schedule.*"   → q.schedules   → DLX → q.schedules.dlq
  ├── routing key "ecommerce.*"  → q.ecommerce   → DLX → q.ecommerce.dlq
  ├── routing key "etl.*"        → q.etl         → DLX → q.etl.dlq
  ├── routing key "notification.*" → q.notifications → DLX → q.notifications.dlq
  └── routing key "audit.*"      → q.audit       → DLX → q.audit.dlq

platform.events.dlx (Dead Letter Exchange)
  └── each DLQ bound by its dead-letter-routing-key
```

### Retry Configuration

```yaml
spring:
  rabbitmq:
    listener:
      simple:
        retry:
          enabled: true
          max-attempts: 3
          initial-interval: 2000  # 2 seconds
          multiplier: 2
          max-interval: 10000     # 10 seconds
```

After 3 failed attempts, messages are routed to the respective DLQ.

### Published Events

| Event | Routing Key | Payload |
|-------|-------------|---------|
| `UserCreatedEvent` | `user.created` | `{ "eventId", "occurredOn", "userId", "name", "email" }` |
| `ModuleCreatedEvent` | `module.created` | `{ "moduleCode", "moduleName" }` |
| `PermissionCreatedEvent` | `permission.created` | `{ "permissionCode", "moduleCode" }` |
| `AccessRuleCreatedEvent` | `accessrule.created` | `{ "moduleCode", "resource", "action" }` |
| `ScheduleCreatedEvent` | `schedule.created` | `{ "scheduleId", "professionalId", "title" }` |
| `ScheduleUpdatedEvent` | `schedule.updated` | `{ "scheduleId", "previousStatus", "newStatus" }` |
| `ScheduleCancelledEvent` | `schedule.cancelled` | `{ "scheduleId", "professionalId", "reason" }` |
| `ScheduleSlotReleasedEvent` | `schedule.slot-released` | `{ "professionalId", "slotStart", "slotEnd" }` |
| `WaitingQueueUpdatedEvent` | `waiting-queue.updated` | `{ "professionalId", "waitingCount" }` |
| `OrderCreatedEvent` | `ecommerce.order.created` | `{ "orderId", "userId", "total" }` |
| `OrderCancelledEvent` | `ecommerce.order.cancelled` | `{ "orderId", "userId", "reason" }` |
| `PaymentApprovedEvent` | `ecommerce.payment.approved` | `{ "paymentId", "orderId", "userId" }` |
| `PaymentRejectedEvent` | `ecommerce.payment.rejected` | `{ "paymentId", "orderId", "reason" }` |
| `StockUpdatedEvent` | `ecommerce.stock.updated` | `{ "productId", "quantityChange", "movementType" }` |
| `ProductCreatedEvent` | `ecommerce.product.created` | `{ "productId", "name", "sku" }` |
| `EtlJobStartedEvent` | `etl.job.started` | `{ "jobExecutionId", "jobName" }` |
| `EtlJobCompletedEvent` | `etl.job.completed` | `{ "jobExecutionId", "jobName", "status", "recordsProcessed" }` |

### JSON Event Format

```json
{
  "eventId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "occurredOn": "2026-05-23T12:30:00.123",
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "660e8400-e29b-41d4-a716-446655440001",
  "total": 149.99
}
```

---

## Database Model Summary

### PostgreSQL Tables

| Table | Module | Purpose |
|-------|--------|---------|
| `users` | Identity | User accounts |
| `refresh_tokens` | Identity | JWT refresh tokens |
| `roles` | Access Control | Role definitions |
| `platform_modules` | Access Control | Module definitions |
| `permissions` | Access Control | Permission definitions |
| `access_rules` | Access Control | Resource-to-permission mapping |
| `user_roles` | Access Control | User-role assignments |
| `user_permissions` | Access Control | Direct user-permission assignments |
| `user_modules` | Access Control | User-module assignments |
| `schedule_resources` | Scheduling | Resources/professionals |
| `schedules` | Scheduling | Appointments |
| `waiting_queue` | Scheduling | Waiting queue entries |
| `categories` | E-Commerce | Product categories |
| `products` | E-Commerce | Product catalog |
| `stock_movements` | E-Commerce | Inventory audit trail |
| `carts` | E-Commerce | Shopping carts |
| `cart_items` | E-Commerce | Cart line items |
| `orders` | E-Commerce | Customer orders |
| `order_items` | E-Commerce | Order line items |
| `payments` | E-Commerce | Payment transactions |
| `audit_logs` | Management | Action audit trail |
| `etl_jobs` | ETL | Job definitions |
| `etl_job_executions` | ETL | Job execution history |
| `etl_invalid_records` | ETL | Validation failures |
| `etl_weather_records` | ETL | Weather ETL results |
| `etl_finance_records` | ETL | Finance ETL results |
| `etl_product_records` | ETL | External product data |
| `etl_holiday_records` | ETL | Holiday data |

### MongoDB Collections

| Collection | Purpose |
|-----------|---------|
| `raw_etl_payloads` | Raw JSON payloads from ETL jobs (complete data as received before transformation) |

---

## AngularJS Routing Summary

| Route | Component | Auth | Parent |
|-------|-----------|------|--------|
| `/login` | `loginComponent` | No | - |
| `/register` | `registerComponent` | No | - |
| `/oauth2/callback?token&refreshToken` | `oauth2CallbackComponent` | No | - |
| `/dashboard` | `dashboardComponent` | Yes | main |
| `/admin/users` | `userListComponent` | Yes | main |
| `/admin/users/create` | `userFormComponent` | Yes | main |
| `/admin/users/:id/edit` | `userEditComponent` | Yes | main |
| `/admin/modules` | `moduleListComponent` | Yes | main |
| `/admin/modules/create` | `moduleFormComponent` | Yes | main |
| `/admin/modules/:id/edit` | `moduleEditComponent` | Yes | main |
| `/admin/permissions` | `permissionListComponent` | Yes | main |
| `/admin/permissions/create` | `permissionFormComponent` | Yes | main |
| `/admin/permissions/:id/edit` | `permissionEditComponent` | Yes | main |
| `/admin/access-rules` | `accessRuleListComponent` | Yes | main |
| `/admin/access-rules/create` | `accessRuleFormComponent` | Yes | main |
| `/admin/access-rules/:id/edit` | `accessRuleEditComponent` | Yes | main |
| `/scheduling/calendar` | `schedulingCalendarComponent` | Yes | main |
| `/scheduling/appointments` | `appointmentListComponent` | Yes | main |
| `/scheduling/appointments/create` | `appointmentFormComponent` | Yes | main |
| `/scheduling/appointments/:id/edit` | `appointmentFormComponent` | Yes | main |
| `/scheduling/queue` | `waitingQueueComponent` | Yes | main |
| `/ecommerce/products` | `productListComponent` | Yes | main |
| `/ecommerce/products/create` | `productFormComponent` | Yes | main |
| `/ecommerce/products/:id/edit` | `productFormComponent` | Yes | main |
| `/ecommerce/cart` | `cartComponent` | Yes | main |
| `/ecommerce/orders` | `orderListComponent` | Yes | main |
| `/ecommerce/orders/:id` | `orderDetailComponent` | Yes | main |
| `/ecommerce/payments` | `orderListComponent` | Yes | main |
| `/management/dashboard` | `managementDashboardComponent` | Yes | main |
| `/management/audit-logs` | `auditLogListComponent` | Yes | main |
| `/etl/jobs` | `etlJobListComponent` | Yes | main |
| `/etl/jobs/:id` | `etlJobDetailComponent` | Yes | main |
| `/etl/executions` | `etlExecutionListComponent` | Yes | main |
| `/unauthorized` | `unauthorizedComponent` | No | - |
| `/not-found` | `notFoundComponent` | No | - |

---

## Getting Started

### Prerequisites

- [Docker](https://docs.docker.com/get-docker/) (26+)
- [Docker Compose](https://docs.docker.com/compose/install/) (v2+)
- [Java 21](https://adoptium.net/) (for local backend development)
- [Maven 3.9+](https://maven.apache.org/download.cgi) (for local backend build)
- [Node.js 18+](https://nodejs.org/) (for local frontend development)

### Clone and Setup

```bash
git clone <repository-url>
cd enterprise-platform
```

### Environment Variables

```bash
cp .env.example .env
# Review and modify the values in .env
```

Key environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `JWT_SECRET` | `change-this...` | HS256 secret key (must be Base64-encoded, >=256 bits) |
| `JWT_ACCESS_EXPIRATION_SECONDS` | `3600` | Access token TTL (1 hour) |
| `JWT_REFRESH_EXPIRATION_SECONDS` | `86400` | Refresh token TTL (24 hours) |
| `INITIAL_ADMIN_EMAIL` | `admin@platform.com` | First admin email |
| `INITIAL_ADMIN_PASSWORD` | `Admin@123456` | First admin password |
| `PAYMENT_APPROVAL_RATE` | `0.85` | Simulated payment success rate |
| `GOOGLE_CLIENT_ID` | - | Google OAuth2 client ID |
| `GOOGLE_CLIENT_SECRET` | - | Google OAuth2 client secret |
| `LOG_LEVEL` | `INFO` | Application log level |

### Run with Docker Compose

```bash
docker compose up -d
```

This starts all services: PostgreSQL, MongoDB, RabbitMQ, backend, and frontend.

### Run Backend Locally

Start infrastructure services only:

```bash
docker compose up -d postgres mongodb rabbitmq
```

Run the backend:

```bash
cd backend
./mvnw spring-boot:run
```

### Run Frontend Locally

```bash
cd frontend
npm install
npm start
```

The frontend runs at `http://localhost:4200` with live-reload via `http-server`.

### Deploy to Kubernetes

#### Prerequisites

- [Kubernetes cluster](https://kind.sigs.k8s.io/) (local) or any K8s provider
- [kubectl](https://kubernetes.io/docs/tasks/tools/) configured
- [Kustomize](https://kustomize.io/) (built into `kubectl` v1.21+)
- Container images published to a registry accessible by the cluster

#### Build and Push Images

```bash
# Backend
docker build -t your-registry/enterprise-platform-backend:latest ./backend
docker push your-registry/enterprise-platform-backend:latest

# Frontend
docker build -t your-registry/enterprise-platform-frontend:latest ./frontend
docker push your-registry/enterprise-platform-frontend:latest
```

> Update `image:` fields in `k8s/05-backend.yaml` and `k8s/06-frontend.yaml` to match your registry/image names.

#### Deploy

```bash
cd k8s
kubectl apply -k .
```

This creates the `enterprise-platform` namespace and deploys all resources:

| Component | Resource Type | Replicas |
|-----------|--------------|----------|
| PostgreSQL | StatefulSet + PVC + Service (headless) | 1 |
| MongoDB | StatefulSet + PVC + Service (headless) | 1 |
| RabbitMQ | Deployment + PVC + Service | 1 |
| Backend API | Deployment + Service | 2 |
| Frontend | Deployment + Service | 2 |
| Ingress | Ingress (nginx) | - |

#### Verify

```bash
kubectl get all -n enterprise-platform
kubectl get ingress -n enterprise-platform
```

#### Access

If using `platform.local` as the Ingress host, add this to `/etc/hosts`:

```
127.0.0.1 platform.local
```

Then open `http://platform.local` in your browser.

For Minikube:

```bash
minikube tunnel
# Access via Ingress IP
```

#### Scaling

```bash
kubectl scale deployment backend --replicas=3 -n enterprise-platform
kubectl scale deployment frontend --replicas=3 -n enterprise-platform
```

#### Clean Up

```bash
kubectl delete ns enterprise-platform
```

#### Kubernetes Manifest Files

All manifests are in the `k8s/` directory:

```
k8s/
├── 00-namespace.yaml      # Namespace: enterprise-platform
├── 01-configmap.yaml       # ConfigMap + Secrets
├── 02-postgres.yaml        # PostgreSQL StatefulSet + PVC + Service
├── 03-mongodb.yaml         # MongoDB StatefulSet + PVC + Service
├── 04-rabbitmq.yaml        # RabbitMQ Deployment + PVC + Service
├── 05-backend.yaml         # Backend Deployment (2 replicas) + Service
├── 06-frontend.yaml        # Frontend Deployment (2 replicas) + Service
├── 07-ingress.yaml         # Ingress (nginx) + RabbitMQ management Service
└── kustomization.yaml      # Kustomize root
```

---

## API Documentation

Swagger/OpenAPI documentation is available when the `springdoc-openapi-starter-webmvc-ui` dependency is added:

```
http://localhost:8080/swagger-ui.html
```

The dependency is not included by default but can be added to `pom.xml`:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

---

## Accessing Services

| Service | URL | Credentials |
|---------|-----|-------------|
| Backend API | `http://localhost:8080` | JWT-based |
| Frontend | `http://localhost:4200` | - |
| RabbitMQ Management | `http://localhost:15672` | `guest` / `guest` |
| PostgreSQL | `localhost:5432` | `postgres` / `postgres` (database: `enterprise_platform`) |
| MongoDB | `localhost:27017` | `root` / `root` (database: `enterprise_platform`) |
| Backend Health | `http://localhost:8080/actuator/health` | Public |

---

## Default Credentials

| Role | Email | Password |
|------|-------|----------|
| **Administrator** | `admin@platform.com` | `Admin@123456` |

The admin user has all roles, all permissions, and access to all modules.

---

## Running Tests

### Backend Tests

```bash
cd backend
./mvnw test
```

The backend uses **Testcontainers** to spin up PostgreSQL, MongoDB, and RabbitMQ containers for integration tests.

### Frontend Tests

The frontend is a static AngularJS application. Refer to the `scripts` section in `frontend/package.json` for any test commands. Currently, no test framework is configured.

---

## Example API Payloads

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@platform.com",
    "password": "Admin@123456"
  }'
```

### Create User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePass@123"
  }'
```

### Create Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wireless Bluetooth Headphones",
    "description": "Noise-canceling over-ear headphones",
    "price": 149.99,
    "categoryId": "550e8400-e29b-41d4-a716-446655440000",
    "sku": "WBH-001",
    "stockQuantity": 50,
    "minStockQuantity": 5
  }'
```

### Create Schedule

```bash
curl -X POST http://localhost:8080/api/schedules \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Dental Consultation",
    "description": "Regular checkup appointment",
    "professionalId": "660e8400-e29b-41d4-a716-446655440001",
    "startTime": "2026-06-01T09:00:00",
    "endTime": "2026-06-01T10:00:00",
    "notes": "Please arrive 15 minutes early"
  }'
```

---

## Project Structure

```
enterprise-platform/
├── .env.example                     # Environment variable template
├── .gitignore                       # Git ignore rules
├── docker-compose.yml               # Multi-service orchestration
├── k8s/                             # Kubernetes manifests (Kustomize)
│   ├── 00-namespace.yaml
│   ├── 01-configmap.yaml
│   ├── 02-postgres.yaml
│   ├── 03-mongodb.yaml
│   ├── 04-rabbitmq.yaml
│   ├── 05-backend.yaml
│   ├── 06-frontend.yaml
│   ├── 07-ingress.yaml
│   └── kustomization.yaml
│
├── backend/
│   ├── Dockerfile                   # Multi-stage Maven + JRE build
│   ├── pom.xml                      # Maven dependencies (Spring Boot 3.2.4, etc.)
│   └── src/main/
│       ├── java/com/example/platform/
│       │   ├── PlatformApplication.java
│       │   ├── shared/
│       │   │   ├── config/          # App config (JWT, Admin, Payment, WebSocket, Jackson, Flyway)
│       │   │   ├── domain/          # Base entities, CorrelationId
│       │   │   ├── exceptions/      # GlobalExceptionHandler, custom exceptions
│       │   │   ├── infrastructure/  # BaseRepository
│       │   │   ├── messaging/       # RabbitMQConfig, EventPublisher, DomainEvent
│       │   │   └── security/        # JWT, filters, AccessDecisionService, OAuth2, SecurityConfig
│       │   └── modules/
│       │       ├── identity/        # Auth, users, refresh tokens
│       │       ├── accesscontrol/   # Roles, permissions, modules, access rules
│       │       ├── scheduling/      # Appointments, resources, waiting queue
│       │       ├── ecommerce/       # Products, cart, orders, payments, stock
│       │       ├── management/      # Dashboard, audit logs
│       │       └── etl/            # Job definitions, executions, weather/finance/products/holidays
│       └── resources/
│           ├── application.yml      # Main config
│           └── db/migration/
│               └── V1__init_schema.sql  # Flyway DDL
│
├── frontend/
│   ├── Dockerfile                   # Nginx static serving
│   ├── nginx.conf                   # Reverse proxy config
│   ├── package.json                 # AngularJS 1.8.3, UI-Router, STOMP, SockJS
│   ├── angular.json
│   └── src/
│       ├── index.html               # SPA entry point
│       ├── environments/
│       │   └── environment.js       # API URLs
│       ├── styles.css
│       └── app/
│           ├── app.module.js        # Module definition
│           ├── app.config.js        # HTTP interceptor, routing config
│           ├── app.routes.js        # UI-Router state definitions
│           ├── core/
│           │   ├── auth/            # AuthService, TokenService, PermissionService, interceptor
│           │   ├── guards/          # AuthGuard, PermissionGuard
│           │   ├── api/             # API clients (auth, users, modules, permissions, etc.)
│           │   ├── websocket/       # WebSocketService (STOMP + SockJS)
│           │   └── layout/          # Header, sidebar, main layout
│           └── modules/
│               ├── auth/            # Login, register, OAuth2 callback
│               ├── dashboard/       # Dashboard
│               ├── users/           # User CRUD
│               ├── admin/           # Modules, permissions, access rules CRUD
│               ├── scheduling/      # Calendar, appointments, waiting queue
│               ├── ecommerce/       # Products, cart, orders, payments
│               ├── management/      # Dashboard metrics, audit logs
│               └── etl/            # Job definitions, executions
└── README.md
```

---

## Future Improvements

- **Add Spring Cloud Gateway** — API gateway for centralized routing, rate limiting, and cross-cutting concerns
- **CI/CD pipeline** — Automated build, test, and deployment using GitHub Actions or GitLab CI
- **Real external API integration for ETL** — Replace mock data with real weather, finance, and product APIs
- **Add comprehensive Swagger/OpenAPI** — Fully documented REST API with interactive Swagger UI
- **Add Redis caching** — Cache frequently accessed data (products, schedules, permissions) for reduced latency
- **Add ELK stack for logging** — Centralized logging with Elasticsearch, Logstash, and Kibana
- **Add rate limiting** — Protect APIs from abuse with token bucket or sliding window rate limiting
- **Add multi-tenancy** — Support multiple organizations/clients with data isolation
- **Add end-to-end tests with Cypress** — E2E test suite covering critical user flows

---

## License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).
