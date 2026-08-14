# NotiX — Low-Level Design (LLD)

## 1. End-to-End Event Flow

``` mermaid
sequenceDiagram
    participant Client
    participant API
    participant DB as PostgreSQL
    participant W as Outbox Worker
    participant R as RabbitMQ
    participant C as Consumer
    participant Redis

    Client->>API: Create event
    API->>DB: Business transaction + outbox event
    DB-->>API: Commit
    API-->>Client: Accepted

    W->>Redis: Acquire worker lock
    W->>DB: Fetch pending outbox event
    W->>R: Publish event
    R-->>W: Publisher Confirm ACK
    W->>DB: Mark event published
    W->>Redis: Release lock

    R->>C: Deliver message
    C->>DB: Atomic event claim

    alt New event
        DB-->>C: 1 row inserted
        C->>C: Business processing
        C->>R: ACK
    else Duplicate
        DB-->>C: 0 rows inserted
        C->>R: ACK
    end
```

## 2. Idempotency

Table:

``` text
processed_events
-----------------------------
event_id       PRIMARY KEY
processed_at
```

Atomic claim:

``` sql
INSERT INTO processed_events (event_id, processed_at)
VALUES (:eventId, CURRENT_TIMESTAMP)
ON CONFLICT (event_id) DO NOTHING;
```

Return value:

``` text
1 → new event claimed
0 → duplicate event
```

This is preferable to a separate `SELECT` followed by `INSERT`, because
concurrent consumers could otherwise race.

## 3. Consumer Decision Flow

``` mermaid
flowchart TD
    A[Receive message] --> B[Extract eventId]
    B --> C[Atomic claimEvent]
    C --> D{Inserted?}

    D -->|1| E[Business processing]
    E --> F{Success?}
    F -->|Yes| G[ACK]
    F -->|No| H[NACK requeue=false]

    D -->|0| I[Duplicate event]
    I --> J[Skip business processing]
    J --> G

    H --> K[Retry queue]
    K --> L[TTL expires]
    L --> M[Main queue]
    M --> A

    K --> N{Retry limit reached?}
    N -->|Yes| O[Final DLQ]
```

## 4. RabbitMQ Topology

``` mermaid
flowchart LR
    EX[notification.exchange] -->|notification.created| Q[notification.processing.queue]
    Q -->|NACK requeue=false| RX[notification.retry.exchange]
    RX -->|notification.retry| RQ[notification.retry.queue]
    RQ -->|TTL + DLX| EX
    Q --> DEX[notification.dlx]
    DEX -->|notification.failed| DLQ[notification.dlq]
```

## 5. Queue Responsibilities

### Processing Queue

The normal consumer queue.

Properties:

- Durable
- Manual consumer acknowledgements
- Dead-letter configuration for retry handling

### Retry Queue

Temporary holding area for failed messages.

Uses:

``` text
x-message-ttl
x-dead-letter-exchange
x-dead-letter-routing-key
```

The current development TTL is intentionally short so the retry cycle
can be observed quickly.

### Final DLQ

Contains events that exceeded the configured retry limit or were
explicitly routed to the terminal failure path.

## 6. ACK Semantics

### New successful event

``` text
Receive
  ↓
claimEvent() = 1
  ↓
Business processing
  ↓
ACK
```

### Duplicate

``` text
Receive
  ↓
claimEvent() = 0
  ↓
Skip processing
  ↓
ACK
```

### Failure

``` text
Receive
  ↓
Business processing fails
  ↓
NACK(requeue=false)
  ↓
Retry queue
```

A duplicate is not a failure. It is an expected consequence of
at-least-once delivery.

## 7. Publisher Confirm Flow

``` mermaid
sequenceDiagram
    participant DB as PostgreSQL
    participant W as Outbox Worker
    participant R as RabbitMQ

    W->>DB: Fetch pending event
    W->>R: Publish
    R-->>W: Confirm ACK
    W->>DB: Mark published
```

If publishing is not confirmed, the event must remain retryable rather
than being permanently treated as published.

## 8. Publisher Returns

Current RabbitMQ configuration enables:

``` yaml
spring:
  rabbitmq:
    publisher-confirm-type: correlated
    publisher-returns: true
    template:
      mandatory: true
```

Publisher confirm and publisher return represent different conditions:

``` text
Confirm → broker accepted the publish
Return  → broker could not route the message
```

## 9. Retry Lifecycle

Example:

``` text
retry=0
  ↓ failure
Retry Queue
  ↓ TTL
retry=1
  ↓ failure
Retry Queue
  ↓ TTL
retry=2
  ↓ failure
Retry Queue
  ↓ TTL
retry=3
  ↓ failure
Final DLQ
```

The exact delay/backoff policy can be made configurable as the project
is hardened.

## 10. Distributed Worker Coordination

``` text
Worker A ──┐
           ├── acquire distributed lock
Worker B ──┘
                 ↓
          protected operation
                 ↓
            release lock
```

Redis is used for distributed coordination.

The database uniqueness constraint remains the authoritative protection
for event idempotency.

## 11. Crash-After-Commit Test

The project was tested with a temporary failure injected after
successful database processing but before RabbitMQ ACK.

Observed behavior:

``` text
First delivery
    ↓
processed_events INSERT
    ↓
DB commit
    ↓
Crash before ACK
    ↓
RabbitMQ redelivery
    ↓
Same eventId
    ↓
ON CONFLICT DO NOTHING
    ↓
Duplicate Event
    ↓
Skip business processing
    ↓
ACK
```

The database contained exactly one row for the event.

This demonstrates:

- At-least-once delivery
- Durable idempotency
- Correct duplicate handling
- Safe recovery from the DB-commit/ACK failure window

## 12. Important Failure Cases

| Failure                      | Expected behavior                         |
|------------------------------|-------------------------------------------|
| RabbitMQ unavailable         | Outbox remains retryable                  |
| Publisher confirm failure    | Event is not permanently marked published |
| Unroutable publish           | Publisher return detects it               |
| Consumer failure             | NACK with `requeue=false`                 |
| Temporary processing failure | Retry queue                               |
| Retry limit reached          | Final DLQ                                 |
| Consumer crashes before ACK  | RabbitMQ redelivers                       |
| Duplicate delivery           | Atomic claim returns 0; skip and ACK      |
| Multiple workers             | Distributed coordination + DB uniqueness  |

## 13. Current Package-Level Responsibilities

``` text
config/
    RabbitMQ configuration

messaging/
    constants/
    dto/
    consumer/
    publisher/

outbox/
    entity/
    repository/
    service/
    worker/

notification/
    entity/
    repository/
    service/
```

The exact package structure can evolve as the implementation is
refactored.

## 14. Current Technology Stack

``` text
Java 21
Spring Boot
Spring AMQP
Spring Data JPA
PostgreSQL
RabbitMQ
Redis
Maven
```

## 15. Design Rules

### Database is the durable source of truth

RabbitMQ provides delivery; PostgreSQL maintains durable event state.

### Delivery is at least once

The design does not depend on exactly-once delivery.

### Idempotency is explicit

Duplicate events are expected and safely ignored.

### ACK only after the required work is durable

For a new event, processing must reach its required durable state before
ACK.

### Retry is bounded

A permanently failing event must eventually leave the normal processing
path and become observable through the DLQ.

### Concurrency is expected

Multiple workers/consumers must be able to operate without corrupting
event state.
