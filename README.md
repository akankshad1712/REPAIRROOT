# REPAIRROOT
### The Trust Infrastructure for Physical Products.

**Give every physical product a persistent identity. Give every repair a verifiable history. Give every stakeholder a more trustworthy view of a product's lifecycle.**

[![Repository](https://img.shields.io/badge/GitHub-REPAIRROOT-181717?logo=github)](https://github.com/akankshad1712/REPAIRROOT)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql)
![Next.js](https://img.shields.io/badge/Next.js-React%20%2B%20TypeScript-black?logo=nextdotjs)
![Docker](https://img.shields.io/badge/Containerized-Docker-2496ED?logo=docker)
![License](https://img.shields.io/badge/License-Not%20Specified-lightgrey)

---

## 01 — The thesis

Physical products have lifecycles. Their digital histories are fragmented.

A product may pass through manufacturers, distributors, retailers, owners, technicians, repair centers, and resale markets. Yet its identity, maintenance records, and service history are often scattered across disconnected systems.

This creates a fundamental trust problem:

- Product identity is difficult to establish consistently.
- Repair histories are difficult to verify independently.
- Component replacements can become disconnected from product records.
- Ownership transitions can fragment lifecycle information.
- Stakeholders often lack a consistent source of product history.

**REPAIRROOT is an engineering exploration of a persistent, verifiable digital identity layer for physical products.**

The objective is to build infrastructure that connects a physical product to its evolving digital history.

## 02 — Core engineering concepts

| Capability | Engineering objective |
|---|---|
| Persistent product identity | Give each registered product a unique identifier |
| Repair history | Maintain an ordered record of service events |
| Tamper evidence | Detect modifications to previously recorded repair data |
| Chain verification | Recompute hashes and validate record relationships |
| Transaction safety | Serialize concurrent repair writes for the same product |
| API-first architecture | Expose versioned interfaces for future clients |
| Containerized infrastructure | Run the application and supporting services consistently |

### The central design principle

A repair record should not simply describe what happened. It should be cryptographically connected to the history that came before it.

## 03 — System architecture

REPAIRROOT currently follows a modular-monolith architecture.

```mermaid
flowchart TB
    U["Users / API Clients"]
    WEB["Next.js Web Application"]
    API["Spring Boot REST API"]

    subgraph DOMAIN["Application Domain"]
        P["Product Module"]
        R["Repair Module"]
        H["Hash Chain Verification"]
    end

    DB[("PostgreSQL")]
    KC["Keycloak Identity Infrastructure"]

    U --> WEB
    WEB --> API
    API --> P
    API --> R
    R --> H
    P --> DB
    R --> DB
    KC -. "Authentication integration planned" .-> API

    classDef app fill:#172554,color:#fff,stroke:#3b82f6
    classDef data fill:#14532d,color:#fff,stroke:#22c55e
    classDef identity fill:#581c87,color:#fff,stroke:#a855f7

    class WEB,API,P,R,H app
    class DB data
    class KC identity
```

### Architectural decisions

**01. Modular monolith over premature microservices**

Product and repair capabilities remain independently organized within one deployable backend. This keeps transactions, development, and operational complexity manageable while the domain is evolving.

**02. PostgreSQL as the system of record**

Relational persistence provides structured product identity, repair records, uniqueness constraints, and transactional consistency.

**03. Per-product hash chains**

Each product maintains its own sequence of repair records. Every record references the preceding record's hash.

**04. Transactional serialization**

Concurrent repair submissions for the same product must not create competing chain successors. The current implementation locks the product row within a transaction before reading the latest record and appending the next event.

## 04 — Tamper-evident repair history

The repair history uses a SHA-256 hash-chain design.

Conceptually:

```text
Product
   |
   v
Genesis
   |
   v
Repair Record 001
   |
   v
Repair Record 002
   |
   v
Repair Record 003
   |
   v
Repair Record N
```

Each record's hash is calculated from canonicalized record data, including:

- Product identifier
- Technician name
- Diagnosis
- Work performed
- Replaced or used parts
- Previous record hash
- Creation timestamp

Conceptually:

\[
H_n = SHA256(D_n \parallel H_{n-1})
\]

Where:

- \(H_n\) represents the current record hash.
- \(D_n\) represents the current record's canonical data.
- \(H_{n-1}\) represents the preceding record hash.
- The first record references a genesis value.

### Verification process

The verification operation:

1. Loads the product's repair records in chronological order.
2. Checks that each record references the expected preceding hash.
3. Recomputes the record hash from stored data.
4. Compares the recomputed hash against the stored hash.
5. Reports whether the chain passes integrity verification.

**Security boundary:** A valid hash chain demonstrates consistency of the recorded data against the chain. It does not prove that a technician's statement is truthful, establish technician identity, or prevent a privileged database attacker from rewriting the entire chain. External anchoring and independently controlled audit checkpoints remain future work.

## 05 — Concurrency and data consistency

One important engineering challenge is simultaneous repair submissions.

Without serialization, two requests could read the same previous hash and attempt to create competing successors.

REPAIRROOT addresses this in its current service implementation through:

- A database transaction around the append operation.
- A pessimistic write lock on the associated product row.
- Reading the latest repair hash after acquiring the lock.
- Computing the new record hash.
- Persisting the repair record within the transaction.

This design serializes repair appends for an individual product while allowing unrelated products to have independent histories.

## 06 — Technology stack

| Layer | Technology |
|---|---|
| Frontend | Next.js, React, TypeScript |
| Backend | Java 21, Spring Boot |
| API | Spring Web, REST |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL 16 |
| Integrity | Java SHA-256 hashing |
| Identity infrastructure | Keycloak 26.8.2 |
| Containers | Docker, Docker Compose |
| Testing | JUnit 5, Mockito, Spring Boot Test, H2 |
| Build | Maven, npm |

## 07 — Repository structure

```text
REPAIRROOT/
│
├── apps/
│   ├── api/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/repairroot/
│   │   │   │   │   ├── product/
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   ├── domain/
│   │   │   │   │   │   ├── repository/
│   │   │   │   │   │   └── service/
│   │   │   │   │   ├── repair/
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   ├── domain/
│   │   │   │   │   │   ├── repository/
│   │   │   │   │   │   └── service/
│   │   │   │   │   └── shared/
│   │   │   │   └── resources/
│   │   │   └── test/
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   └── web/
│       ├── app/
│       ├── Dockerfile
│       ├── package.json
│       └── next.config.ts
│
├── docs/
│   ├── architecture.md
│   ├── roadmap.md
│   └── security.md
│
├── infra/
│   └── docker-compose.yml
│
├── .env.example
├── .gitignore
└── README.md
```

## 08 — Getting started

### Prerequisites

Install:

- Git
- Docker Desktop with Docker Compose
- Java 21-compatible development environment
- Maven
- Node.js and npm

### 1. Clone the repository

```bash
git clone https://github.com/akankshad1712/REPAIRROOT.git
cd REPAIRROOT
```

### 2. Configure environment variables

Windows PowerShell:

```powershell
Copy-Item .env.example .env
notepad .env
```

Add a strong local Keycloak bootstrap password:

```dotenv
KEYCLOAK_ADMIN_PASSWORD=replace-with-a-strong-local-secret
```

Keep `.env` private. Never commit it.

### 3. Start the infrastructure

```powershell
docker compose --env-file .env -f infra/docker-compose.yml up --build -d
```

### 4. Inspect running services

```powershell
docker compose --env-file .env -f infra/docker-compose.yml ps
```

### 5. Verify the API

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

### 6. Open the local application

| Service | Local address |
|---|---|
| Web application | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| API health | http://localhost:8080/actuator/health |
| Keycloak | http://localhost:8081 |

Keycloak currently runs in development mode. Application-level JWT integration and authorization are not yet complete.

## 09 — API surface

Current versioned API routes:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/products` | Register a product |
| GET | `/api/v1/products` | Retrieve products |
| GET | `/api/v1/products/{id}` | Retrieve a product |
| POST | `/api/v1/products/{productId}/repairs` | Append a repair record |
| GET | `/api/v1/products/{productId}/repairs` | Retrieve repair history |
| GET | `/api/v1/products/{productId}/repairs/verify` | Verify repair-chain integrity |

These are the current backend API routes, not a claim that every planned user workflow is complete.

## 10 — Testing and verification

The current test suite covers core hash-chain and repair-service behavior.

| Test area | Coverage objective |
|---|---|
| Deterministic hashing | Identical canonical input produces identical hashes |
| Field integrity | Changing record data changes its hash |
| Repair verification | Detect broken links and altered record contents |
| Transaction behavior | Exercise repair append behavior |
| Concurrent writes | Validate serialized append behavior |

**Recorded baseline:** 9 automated tests passed in the previously verified test run. A separate PostgreSQL concurrency exercise also validated eight simultaneous repair submissions for one product, followed by a successful chain verification.

These are development test results, not a claim of production-scale performance or comprehensive security certification.

Run the backend tests:

```powershell
cd apps/api
mvn clean test
```

Return to the repository root:

```powershell
cd ../..
```

## 11 — Security model and limitations

REPAIRROOT is being developed with a security-first mindset, but its current implementation is not production-ready.

| Area | Current position |
|---|---|
| Repair hash integrity | Implemented and tested |
| Transactional append | Implemented |
| Product-level concurrency control | Implemented |
| Keycloak infrastructure | Configured locally |
| Spring Security JWT validation | Planned |
| Role-based authorization | Planned |
| Product ownership enforcement | Planned |
| Technician identity verification | Planned |
| Private evidence storage | Planned |
| External immutable audit anchoring | Planned |
| Production backup and recovery | Planned |

The hash-chain mechanism should be understood as tamper evidence, not proof of real-world truth.

See [`docs/security.md`](docs/security.md) for the security considerations and [`docs/architecture.md`](docs/architecture.md) for architectural decisions.

## 12 — Engineering roadmap

### Phase 1 — Core integrity foundation
- [x] Product identity model
- [x] Product REST endpoints
- [x] Repair history model
- [x] SHA-256 hash-chain implementation
- [x] Chain verification
- [x] Transactional repair append
- [x] Product-level concurrency control
- [x] Initial automated tests
- [x] Docker-based local infrastructure

### Phase 2 — Identity and authorization
- [x] Local Keycloak infrastructure
- [ ] Dedicated application realm and clients
- [ ] Spring Security resource-server integration
- [ ] JWT issuer and audience validation
- [ ] Customer, technician, manufacturer, and administrator roles
- [ ] Product ownership and service authorization

### Phase 3 — Product lifecycle intelligence
- [ ] Product ownership transitions
- [ ] Component-level provenance
- [ ] Warranty intelligence
- [ ] Maintenance recommendations
- [ ] Technician verification
- [ ] Repair evidence management

### Phase 4 — Distributed trust and resilience
- [ ] External hash-root anchoring
- [ ] Offline-first repair capture
- [ ] Conflict-aware synchronization
- [ ] Audit and observability
- [ ] Backup and disaster recovery
- [ ] Security and performance testing

## 13 — Design principles

REPAIRROOT is guided by a small set of engineering principles:

**Integrity over convenience**  
Important lifecycle events should have an explicit, verifiable relationship to previous records.

**Consistency before distribution**  
Establish clear transactional boundaries before introducing distributed complexity.

**Modularity without unnecessary fragmentation**  
Keep domain responsibilities separate without prematurely introducing microservices.

**Security as an architectural concern**  
Identity, authorization, privacy, and auditability must be designed into the system rather than added as superficial features.

**Honest engineering**  
Distinguish implemented capabilities, tested behavior, assumptions, and future work.

## 14 — Project status

**Status: Active development · Early engineering foundation**

REPAIRROOT currently demonstrates a product identity model, repair-history API, SHA-256 hash-chain verification, transactional concurrency control, automated tests, and containerized local infrastructure.

It is an evolving engineering project. Production deployment, complete identity integration, ownership controls, external audit anchoring, and operational hardening remain outstanding.

---

## Repository

**GitHub:** https://github.com/akankshad1712/REPAIRROOT

Built as an exploration of trustworthy product lifecycle infrastructure.

*REPAIRROOT — Every product has a history. Make that history verifiable.*
