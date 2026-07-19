# Notix Project Overview

Notix is a Spring Boot backend focused on product stock reservation and notification delivery. The current project exposes simple REST endpoints for creating users, creating products, listing products, and reserving product stock.

At its core, the project is exploring a few important backend patterns:

- Product inventory management with stock reduction during reservations.
- Optimistic locking and retry handling for concurrent stock updates.
- An outbox-style notification flow where successful reservations create pending notification records.
- Scheduled background processing for notifications.
- PostgreSQL persistence through Spring Data JPA.

## What It Is Today

Today, Notix is a compact backend service for learning and validating transaction-safe product reservations. When multiple requests try to reserve the same product stock at the same time, the service uses optimistic locking and retry logic to avoid corrupting inventory counts.

The notification module is currently a foundation. Reservation events are written into a `notification_outbox` table, and a scheduled processor picks up pending notifications for simulated delivery.

## What It May Become

Notix could grow into a reliable order and notification platform. Possible future directions include:

- A real notification system for email, SMS, push, or webhook delivery.
- Stronger retry policies with exponential backoff, max retry limits, and dead-letter handling.
- Order management on top of the current product reservation flow.
- User-facing reservation history and notification status tracking.
- Better observability through structured logs, metrics, tracing, and dashboards.
- Safer test setup using test containers or an isolated test database.
- Authentication and authorization for product and user APIs.

In short, Notix is currently a small concurrency and notification backend, but it has the shape of a future inventory, order, and event-delivery service.
