# User Activity Tracking Service (Event-Driven Architecture)

This project implements a robust, decoupled backend system for tracking user activities using Spring Boot, RabbitMQ, and MySQL. It follows an event-driven architecture where a producer service receives events and publishes them to a message queue, and a consumer service processes these events asynchronously and stores them in a database.

## Architecture Overview

- **Producer Service**: A REST API that accepts user activity events, validates them, and publishes them to RabbitMQ.
- **RabbitMQ**: The message broker that decouples the producer and consumer services.
- **Consumer Service**: A standalone service that listens for events from RabbitMQ and persists them to MySQL.
- **PostgreSQL**: The persistent storage for user activity logs.

## Technologies Used

- **Java 17**
- **Spring Boot 3.2.2**
- **Spring Data JPA**
- **Spring AMQP (RabbitMQ)**
- **RabbitMQ 3.12 (Management Alpine)**
- **PostgreSQL 15**
- **Lombok**
- **Docker & Docker Compose**

## Getting Started

### Prerequisites

- Docker and Docker Compose installed on your machine.

### Setup and Running

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd Tracking-service-RabbitMQ
   ```

2. Start the entire system using Docker Compose:
   ```bash
   docker-compose up --build
   ```

3. The services will be available at:
   - **Producer API**: `http://localhost:8000`
   - **Consumer API**: `http://localhost:8001`
   - **PostgreSQL**: `localhost:5433` (Internal: 5432)
   - **RabbitMQ Management UI**: `http://localhost:15672` (User/Pass: guest/guest)

### API Endpoints

#### Producer Service (POST /api/v1/events/track)

Receives user activity events.

**Request Payload:**
```json
{
  "user_id": 123,
  "event_type": "page_view",
  "timestamp": "2023-10-27T10:00:00",
  "metadata": {
    "page_url": "/products/item-xyz",
    "session_id": "abc123"
  }
}
```

**Response:**
- `202 Accepted`: Event successfully enqueued.
- `400 Bad Request`: Validation error (e.g., missing fields).

#### Health Checks
- Producer: `GET http://localhost:8000/health`
- Consumer: `GET http://localhost:8001/health`

## Database Schema

The `user_activities` table is automatically created and initialized:
- `id`: Primary Key (Serial)
- `user_id`: Integer
- `event_type`: VARCHAR(50)
- `timestamp`: TIMESTAMP
- `metadata`: JSONB

## Running Tests

### Unit Tests
You can run tests within the respective service directories:

**Producer Service:**
```bash
cd producer-service
mvn test
```

**Consumer Service:**
```bash
cd consumer-service
mvn test
```

### Integration Tests (End-to-End)
A comprehensive test script is provided in the `tests` directory to verify the entire pipeline.

**For PowerShell (Windows):**
```powershell
.\tests\test_flow.ps1
```

**For Bash (Linux/Git Bash/macOS):**
```bash
sh ./tests/test_flow.sh
```
This script:
1. Verifies the health status of both services.
2. Checks the initial record count in PostgreSQL.
3. Sends a test event to the Producer API.
4. Waits for asynchronous processing.
5. Verifies that the record has been persisted in the database.

## Resilience and Best Practices

- **Decoupling**: The producer does not depend on the consumer or the database. It only needs RabbitMQ to be available.
- **Asynchronous Processing**: Events are processed in the background, ensuring high API responsiveness.
- **Validation**: Strict input validation on the producer side to ensure data quality.
- **Health Checks**: Both services and infrastructure components have health checks configured in Docker Compose.
- **Graceful Shutdown**: Spring Boot handles SIGTERM to ensure resources are closed properly.
- **Retry Mechanism**: RabbitMQ's default behavior and Spring's listener configuration allow for basic retry logic.

## Challenges Faced

- **JSON Handling in MySQL**: Ensuring Hibernate correctly maps Java `Map` to MySQL's `JSON` column required using `@JdbcTypeCode(SqlTypes.JSON)`.
- **Docker Orchestration**: Setting up health checks correctly to ensure services only start when RabbitMQ and MySQL are ready.
- **Time Formats**: Coordinating ISO 8601 strings across JSON, Java `LocalDateTime`, and MySQL `DATETIME`.
