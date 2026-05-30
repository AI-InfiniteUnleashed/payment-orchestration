# Payment Orchestration System

[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)

A production-grade payment orchestration system inspired by real-world platforms like Yuno. Built to simplify payment operations by routing transactions through multiple payment providers via a single unified API.

---

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Functional Requirements](#functional-requirements)
- [Non-Functional Requirements](#non-functional-requirements)
- [Installation](#installation)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Integration Points](#integration-points)
- [Test Coverage](#test-coverage)
- [Performance Considerations](#performance-considerations)
- [Vibe Coding Prompts](#vibe-coding-prompts)

---

## Overview

The Payment Orchestration System acts as a middleware layer between merchants and payment providers. It abstracts the complexity of managing multiple payment providers, handles intelligent routing, ensures idempotency, and provides complete audit trails for every transaction.

### Key Capabilities
- **Smart Routing** — Routes CARD payments to Provider A and UPI payments to Provider B
- **Retry & Failover** — Automatically retries failed transactions and switches providers on persistent failures
- **Idempotency** — Prevents duplicate payments using Redis-backed idempotency keys
- **Audit Trail** — Maintains complete history of every payment state change
- **Optimistic Locking** — Prevents race conditions on concurrent payment updates

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                      CLIENT                          │
│            (Merchant / API Consumer)                 │
└─────────────────────┬───────────────────────────────┘
                      │ HTTP Request
                      │ X-Idempotency-Key header
                      ▼
┌─────────────────────────────────────────────────────┐
│                 CONTROLLER LAYER                     │
│  - Input validation (@Valid)                         │
│  - Idempotency key extraction                        │
│  - Request/Response mapping                          │
│  - Global exception handling                         │
└─────────────────────┬───────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────┐
│           SERVICE LAYER (Orchestration Engine)       │
│  - Idempotency check (Redis lookup)                  │
│  - Payment state machine management                  │
│  - Transaction management (@Transactional)           │
│  - Audit log generation                              │
└──────────────┬──────────────────┬───────────────────┘
               │                  │
               ▼                  ▼
┌──────────────────────┐  ┌──────────────────────────┐
│    ROUTING ENGINE     │  │    IDEMPOTENCY STORE      │
│  - Strategy Pattern   │  │    (Redis)                │
│  - CARD → Provider A  │  │  - TTL: 24 hours          │
│  - UPI  → Provider B  │  │  - Distributed lock       │
│  - Failover logic     │  │  - Cached responses       │
└──────────┬───────────┘  └──────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────────────┐
│              PROVIDER CONNECTORS                     │
│  ┌─────────────────┐    ┌─────────────────┐         │
│  │   Provider A    │    │   Provider B    │         │
│  │   (CARD/DEBIT/  │    │   (UPI/UPI_QR/  │         │
│  │   CREDIT/NET    │    │   UPI_INTENT/   │         │
│  │   BANKING)      │    │   BNPL/WALLET)  │         │
│  └─────────────────┘    └─────────────────┘         │
│  - Circuit Breaker (Resilience4j)                    │
│  - Retry (max 3 attempts, 1s backoff)                │
│  - Response normalization                            │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│              PERSISTENCE LAYER                       │
│  ┌──────────────────┐  ┌────────────────────────┐   │
│  │  payments table  │  │  payment_audit_logs     │   │
│  │  - Optimistic    │  │  - Full state history   │   │
│  │    locking       │  │  - Provider responses   │   │
│  │  - UUID primary  │  │  - Retry tracking       │   │
│  │    key           │  │  - Indexed queries      │   │
│  └──────────────────┘  └────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

### Design Patterns Used
- **Strategy Pattern** — RoutingStrategy interface with PaymentRoutingStrategy implementation
- **Provider Pattern** — PaymentProvider interface with ProviderA/B connectors
- **Repository Pattern** — JPA repositories for data access
- **Builder Pattern** — Lombok @Builder for all DTOs and entities

---

## Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 21 |
| Framework | Spring Boot | 3.2.5 |
| Database | PostgreSQL | Latest |
| Cache / Idempotency | Redis | Latest |
| ORM | Spring Data JPA | 3.2.5 |
| Retry | Spring Retry | 2.0.11 |
| Circuit Breaker | Resilience4j | 2.3.0 |
| Testing | JUnit 5 + Mockito | Latest |
| Build Tool | Maven | 3.x |
| Lombok | Lombok | 1.18.30 |

---

## Functional Requirements

| # | Requirement | Status |
|---|-------------|--------|
| 1 | Create Payment API | ✅ |
| 2 | Fetch Payment API | ✅ |
| 3 | Routing — CARD → Provider A, UPI → Provider B | ✅ |
| 4 | Retry on provider failure (max 3 attempts) | ✅ |
| 5 | Failover to secondary provider | ✅ |
| 6 | Idempotency via Redis | ✅ |
| 7 | Payment Status Tracking | ✅ |
| 8 | Full Audit Log | ✅ |
| 9 | Cancel Payment | ✅ |

---

## Non-Functional Requirements

| Requirement | Implementation |
|-------------|---------------|
| Reliability | Retry + Failover + Circuit Breaker |
| Consistency | Optimistic locking (@Version) |
| Idempotency | Redis with 24hr TTL |
| Observability | Audit logs with traceId, responseTimeMs |
| Security | Input validation, OWASP headers |
| Scalability | Stateless service, Redis for shared state |
| Maintainability | Interface-driven design, Strategy pattern |

---

## Installation

### Prerequisites
- Java 21
- Maven 3.x
- PostgreSQL 14+
- Redis 7+

### Step 1 — Clone Repository
```bash
git clone https://github.com/AI-InfiniteUnleashed/payment-orchestration.git
cd payment-orchestration
```

### Step 2 — PostgreSQL Setup
```sql
CREATE DATABASE payment_db;
CREATE USER payment_user WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE payment_db TO payment_user;
```

### Step 3 — Redis Setup
```bash
# Mac
brew install redis
brew services start redis

# Ubuntu
sudo apt install redis-server
sudo systemctl start redis
```

### Step 4 — Configuration
Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/payment_db
    username: your_username
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### Step 5 — Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Application starts on `http://localhost:8080`

---

## API Documentation

### Create Payment
```
POST /api/v1/payments
X-Idempotency-Key: <uuid>
Content-Type: application/json
```

**Request Body:**
```json
{
  "amount": 100.00,
  "currency": "INR",
  "paymentMethod": "CARD",
  "merchantId": "MERCHANT_001",
  "customerId": "CUSTOMER_001",
  "cardDetails": {
    "cardNumber": "4111111111111111",
    "cardHolderName": "John Doe",
    "expiryMonth": "12",
    "expiryYear": "2026",
    "cvv": "123"
  }
}
```

**Success Response (201):**
```json
{
  "success": true,
  "message": "Payment processed successfully",
  "traceId": "uuid",
  "timestamp": "2026-05-30T10:00:00",
  "data": {
    "paymentId": "uuid",
    "status": "SUCCESS",
    "provider": "PROVIDER_A",
    "amount": 100.00,
    "currency": "INR"
  }
}
```

---

### Fetch Payment
```
GET /api/v1/payments/{paymentId}
```

---

### Payment Status
```
GET /api/v1/payments/{paymentId}/status
```

---

### Payment History
```
GET /api/v1/payments/{paymentId}/history
```

---

### Cancel Payment
```
PATCH /api/v1/payments/{paymentId}/cancel
```

---

### Merchant Payments
```
GET /api/v1/payments/merchant/{merchantId}
```

---

## Integration Points

### Provider A (CARD Payments)
- **Supported Methods:** CARD, CREDIT_CARD, DEBIT_CARD, PREPAID_CARD, NET_BANKING
- **Failover:** Routes to Provider B on 3 consecutive failures
- **Circuit Breaker:** Opens after 50% failure rate in 10 requests

### Provider B (UPI Payments)
- **Supported Methods:** UPI, UPI_QR, UPI_INTENT, BNPL, WALLET
- **Failover:** Routes to Provider A on 3 consecutive failures
- **Circuit Breaker:** Opens after 50% failure rate in 10 requests

### Redis (Idempotency Store)
- **Key Format:** `idempotency:<idempotency-key>`
- **TTL:** 24 hours
- **Purpose:** Prevents duplicate payment processing

### PostgreSQL (Persistence)
- **Tables:** `payments`, `payment_audit_logs`
- **Indexes:** `paymentId`, `merchantId`, `status`, `createdAt`

---

## Test Coverage

### Sanity Tests
| Test | Description |
|------|-------------|
| createPayment_ValidCardRequest | CARD payment created, routed to Provider A |
| createPayment_ValidUpiRequest | UPI payment created, routed to Provider B |
| getPayment_ExistingId | Payment fetched by valid ID |
| cancelPayment_PendingPayment | PENDING payment cancelled successfully |

### Regression Tests
| Test | Description |
|------|-------------|
| createPayment_DuplicateRequest | Same idempotency key returns cached response |
| cancelPayment_SuccessPayment | Cannot cancel SUCCESS payment |
| cancelPayment_FailedPayment | Cannot cancel FAILED payment |
| getPaymentsByMerchant | All merchant payments fetched |

### Negative Tests
| Test | Expected | Description |
|------|----------|-------------|
| createPayment_MissingIdempotencyKey | 400 | Header missing |
| createPayment_NegativeAmount | 400 | Amount < 0 |
| createPayment_InvalidCurrency | 400 | Currency not 3 uppercase chars |
| createPayment_MissingPaymentMethod | 400 | Payment method null |
| createPayment_ExceedsMaxAmount | 400 | Amount > 1,000,000 |
| getPayment_NonExistingId | 404 | Payment not found |

### Integration Tests
| Test | Description |
|------|-------------|
| Routing CARD → Provider A | End to end routing validation |
| Routing UPI → Provider B | End to end routing validation |
| Failover Provider A → B | Provider failure triggers failover |
| Redis idempotency | Cache hit returns same response |

---

## Performance Considerations

| Metric | Value | Notes |
|--------|-------|-------|
| Retry attempts | 3 | With 1s exponential backoff |
| Idempotency TTL | 24 hours | Redis key expiry |
| Circuit Breaker window | 10 requests | Sliding window |
| Failure threshold | 50% | Circuit opens |
| Circuit recovery | 10 seconds | Wait before half-open |
| DB Optimistic Lock | @Version | Prevents concurrent update conflicts |
| Audit log indexes | paymentId, changedAt | Fast query performance |

---

## Vibe Coding Prompts

```
1. "Build a production-grade payment orchestration system in Spring Boot 3 
   with routing, retry, failover, and idempotency. Use interface-driven 
   design with Strategy pattern for routing."

2. "Implement Redis-backed idempotency service with TTL, distributed key 
   management, and graceful error handling for a payment system."

3. "Create a comprehensive audit log system for payment state transitions 
   with provider response tracking, retry attempt counting, and indexed 
   queries."

4. "Write production-grade JUnit 5 tests with MockMvc for a payment 
   controller — include positive, negative, and edge case scenarios 
   with proper validation testing."

5. "Implement Resilience4j circuit breaker with retry for payment provider 
   connectors in Spring Boot — configure sliding window, failure threshold, 
   and recovery time."
```

---

## Project Structure

```
src/main/java/payment/
├── controller/
│   └── PaymentController.java
├── service/
│   ├── PaymentOrchestrator.java (interface)
│   └── impl/
│       └── PaymentOrchestratorImpl.java
├── routing/
│   ├── RoutingStrategy.java (interface)
│   └── impl/
│       └── PaymentRoutingStrategy.java
├── provider/
│   ├── PaymentProvider.java (interface)
│   └── impl/
│       ├── ProviderAConnector.java
│       └── ProviderBConnector.java
├── idempotency/
│   ├── IdempotencyStore.java (interface)
│   └── impl/
│       └── RedisIdempotencyStore.java
├── entity/
│   ├── Payment.java
│   └── PaymentAuditLog.java
├── dto/
│   ├── PaymentRequestDTO.java
│   ├── PaymentResponseDTO.java
│   ├── ApiResponseDTO.java
│   ├── ProviderResponse.java
│   ├── CardDetailsDTO.java
│   ├── UpiDetailsDTO.java
│   └── AddressDTO.java
├── enums/
│   ├── PaymentStatus.java
│   ├── PaymentMethod.java
│   ├── ProviderType.java
│   └── AuditAction.java
├── exception/
│   ├── PaymentNotFoundException.java
│   ├── DuplicatePaymentException.java
│   ├── ProviderException.java
│   ├── PaymentProcessingException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── PaymentRepository.java
│   └── PaymentAuditLogRepository.java
└── config/
    ├── RedisConfig.java
    └── JpaConfig.java
```

## Execution Guide

### Run Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=PaymentControllerTest
```

### Build JAR
```bash
mvn clean package -DskipTests
```

### Run JAR
```bash
java -jar target/payment-orchestrattion-0.0.1-SNAPSHOT.jar
```

### Test APIs with curl

**Create Payment:**
```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: $(uuidgen)" \
  -d '{
    "amount": 100.00,
    "currency": "INR",
    "paymentMethod": "CARD",
    "merchantId": "MERCHANT_001"
  }'
```

**Fetch Payment:**
```bash
curl http://localhost:8080/api/v1/payments/{paymentId}
```