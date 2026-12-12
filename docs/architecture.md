# Architecture Decision Record

## ADR-001: Modular monolith before microservices
**Decision:** One Spring Boot deployable with domain packages (`product`, `repair`, `shared`).

**Why:** The initial domain and team size do not justify distributed transactions, service discovery, multiple deployment pipelines, or network failure modes. Package boundaries and application services keep future extraction possible.

## ADR-002: Append-only repair events
Repair events are inserted, never updated through the application API. Each event stores `previousHash` and `recordHash`. The hash is computed from a canonical sequence of fields, including the previous hash. A product's events form an independently verifiable chain.

## ADR-003: PostgreSQL as system of record
Relational constraints protect serial-number uniqueness and product/event relationships. Redis is optional and is not required for correctness in this MVP.

## ADR-004: Versioned REST API
All public endpoints begin with `/api/v1`. DTOs isolate the API contract from persistence entities.

## Critical consistency rule
Appending a repair event runs in one database transaction. The latest event is read while the product row is pessimistically locked, then the next event is inserted. This serializes concurrent appends for a given product and prevents two events from using the same predecessor hash.
