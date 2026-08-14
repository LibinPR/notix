# NotiX — High-Level Design (HLD)

## Overview

NotiX is a reliable notification/event-processing backend built around
**at-least-once delivery, transactional persistence, bounded retries,
dead-letter handling, and idempotent processing**.

### Current stack

- Java 21
- Spring Boot
- PostgreSQL
- RabbitMQ
- Redis
- Spring Data JPA
- Maven

## High-Level Architecture

``` mermaid
flowchart LR
    C[Clients / Producers] --> API[NotiX API]
    API --> DB[(PostgreSQL)]
    DB --> W[Outbox Worker]
    W -->|Publisher Confirm| RMQ[RabbitMQ]
    RMQ --> Q[Processing Queue]
    Q --> CON[Notification Consumer]
    CON --> ID[(processed_events)]
    CON --> B[Business Processing]
    CON -->|ACK| Q
    CON -->|NACK requeue=false| R[Retry Queue]
    R -->|TTL + DLX| RMQ
    CON --> DLQ[Final DLQ]
    CON -.-> REDIS[(Redis)]
```

## Components

### 1. NotiX API

Receives notification/event requests.

Responsibilities:

- Request validation
- Business operation
- Transactional outbox creation
- Returning an accepted response

### 2. PostgreSQL

Durable application state.

Important tables include:

- Outbox events
- Processed event IDs
- Notification state
- Retry metadata

`processed_events` is the durable idempotency boundary.

### 3. Outbox Worker

Periodically fetches pending outbox events and publishes them to
RabbitMQ.

Uses:

- Scheduled polling
- Worker coordination/locking
- RabbitMQ publisher confirms
- Retry metadata

### 4. RabbitMQ

Provides asynchronous, at-least-once message delivery.

Topology contains:

- Notification exchange
- Processing queue
- Retry exchange
- Retry queue
- Dead-letter exchange
- Final DLQ

### 5. Notification Consumer

The consumer:

1.  Receives a message
2.  Atomically claims the event ID
3.  Processes new events
4.  ACKs successful events
5.  ACKs known duplicates
6.  NACKs failed processing with `requeue=false`

### 6. Redis

Used for distributed coordination/locking when multiple workers or
application instances operate concurrently.

PostgreSQL remains the durable source of truth.

## Reliability Model

``` text
At-least-once delivery
        +
Durable idempotency
        +
Bounded retry
        +
Dead-letter handling
        =
Reliable event processing
```

## Crash Scenario

``` mermaid
sequenceDiagram
    participant R as RabbitMQ
    participant C as Consumer
    participant DB as PostgreSQL

    R->>C: Deliver event
    C->>DB: INSERT processed_events
    DB-->>C: Commit
    Note over C: Application crashes before ACK
    R->>C: Redeliver same event
    C->>DB: ON CONFLICT DO NOTHING
    DB-->>C: 0 rows inserted
    C->>C: Skip business processing
    C->>R: ACK
```

This failure scenario was explicitly tested in the project.

## Retry Model

``` text
Processing failure
       ↓
NACK(requeue=false)
       ↓
Retry queue
       ↓
TTL expires
       ↓
Main processing queue
       ↓
Retry again
       ↓
Maximum retries reached
       ↓
Final DLQ
```

## Key Design Properties

- Transactional outbox
- At-least-once delivery
- Publisher confirms
- Publisher returns
- Manual consumer acknowledgements
- Delayed retry using TTL + DLX
- Bounded retries
- Final DLQ
- Atomic idempotency
- Distributed worker coordination
- Horizontal scalability

## Future Production Hardening

Before treating the system as fully production-ready, harden:

- Configurable retry/backoff policies
- Structured logging
- Metrics and alerting
- Health checks
- Authentication/authorization
- Rate limiting
- Multiple consumer instances
- RabbitMQ recovery testing
- Database query/index tuning
- Redis failure behavior
- DLQ replay tooling
- Integration/failure-injection tests
- Containerized deployment
- CI/CD
- Secrets management
- Graceful shutdown
