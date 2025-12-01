
---
# Banking System – Microservices Architecture

## Overview

This project implements a distributed Banking System using a microservices architecture. The system consists of independent services for account management, transaction processing, and notifications. These services communicate through REST APIs and use a centralized service discovery mechanism.

## Architecture Components

### 1. Discovery Server (Eureka Server)

* Provides service registry and discovery.
* Allows services to register and communicate dynamically.
* Runs on port **8761**.

### 2. API Gateway (Spring Cloud Gateway)

* Single entry point for all client requests.
* Handles routing and request filtering.
* Includes a Correlation ID filter for request tracing.
* Runs on port **8080**.

### 3. Account Service

* Handles account creation, retrieval, balance updates, status updates, and deletion.
* Account number is auto-generated using the format:
  **First 3 letters of holder name (uppercase) + 4 random digits**
  Example: `RAV4821`.
* Stores account details in MongoDB.
* Runs on port **8081**.

### 4. Transaction Service

* Handles deposits, withdrawals, and fund transfers.
* Communicates with Account Service using REST.
* Sends notifications to the Notification Service after successful transactions.
* Uses Resilience4j Circuit Breaker for fault tolerance.
* Stores transaction data in MongoDB.
* Runs on port **8082**.

### 5. Notification Service

* Receives notification requests from the Transaction Service.
* Simulates notification sending through logging.
* Runs on port **8083**.

## Technology Stack

* Java 17
* Spring Boot 3
* Spring Cloud Gateway
* Spring Cloud Netflix Eureka
* Spring Web
* MongoDB
* Resilience4j
* JUnit 5 & Mockito
* Dockerfile support for all services

## Service Ports

| Service              | Port |
| -------------------- | ---- |
| Discovery Server     | 8761 |
| API Gateway          | 8080 |
| Account Service      | 8081 |
| Transaction Service  | 8082 |
| Notification Service | 8083 |

## Key API Endpoints

### Account Service

* POST `/api/accounts`
* GET `/api/accounts/{accountNumber}`
* PUT `/api/accounts/{accountNumber}/balance?balance=`
* PUT `/api/accounts/{accountNumber}/status?status=`
* DELETE `/api/accounts/{accountNumber}`

### Transaction Service

* POST `/api/transactions/deposit`
* POST `/api/transactions/withdraw`
* POST `/api/transactions/transfer`
* GET `/api/transactions/account/{accountNumber}`

### Notification Service

* POST `/api/notifications/send`

## Running Order

1. Start Discovery Server
2. Start API Gateway
3. Start Account Service
4. Start Transaction Service
5. Start Notification Service

Access the Eureka dashboard at:

```
http://localhost:8761
```

## Testing

### Run all tests:

```
mvn test
```

Tests use JUnit 5 and Mockito to validate key service logic.

## Database

MongoDB is used for persistent storage.
Default configuration:

```
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
```

Collections used:

* accounts
* transactions

## Docker Support

Each service includes its own Dockerfile:

```
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE <service-port>
ENTRYPOINT ["java","-jar","/app/app.jar"]
```

Docker execution is optional.

## Project Structure

```
banking-microservices/
├── discovery-server/
├── api-gateway/
├── account-service/
├── transaction-service/
├── notification-service/
└── README.md
```

---

