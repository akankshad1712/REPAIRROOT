
<div align="center">

# ◈ REPAIRROOT
### THE TRUST INFRASTRUCTURE FOR PHYSICAL PRODUCTS

**Every product has a story. Every repair deserves proof. Every lifecycle deserves trust.**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Next.js](https://img.shields.io/badge/Next.js-15-000000?style=for-the-badge&logo=nextdotjs&logoColor=white)](https://nextjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Keycloak](https://img.shields.io/badge/Keycloak-26.8.2-4D4D4D?style=for-the-badge&logo=keycloak&logoColor=white)](https://www.keycloak.org/)

**PRODUCT IDENTITY · REPAIR INTELLIGENCE · TAMPER-EVIDENT HISTORY · LIFECYCLE TRUST**

[Overview](#-overview) · [Architecture](#-system-architecture) · [Features](#-core-capabilities) · [API](#-api-reference) · [Testing](#-testing-and-verification) · [Setup](#-local-development)

</div>

---

## ◈ 01 — Overview

**REPAIRROOT** is a digital product passport platform designed to establish a structured, traceable, and verifiable history for physical products.

Product information is often fragmented across manufacturers, retailers, service centres, technicians, and customers. Repair records can be difficult to validate, and product lifecycle information is rarely available through a unified system.

REPAIRROOT aims to solve this problem through persistent product identities, structured repair records, and cryptographic hash-chain integrity verification.

### The vision

> Build trust into the entire lifecycle of a physical product — from its identity to its repair history and beyond.

### The problem we address

| Industry challenge | REPAIRROOT approach |
|---|---|
| Fragmented product records | Persistent digital product identity |
| Unverified repair history | SHA-256 hash-linked repair records |
| Limited lifecycle transparency | Structured product information |
| Difficult integrity verification | Dedicated hash-chain verification |
| Disconnected service workflows | Versioned REST API |
| Concurrent record updates | Transactional database locking |

---

## ◈ 02 — Platform at a Glance

| Attribute | Details |
|---|---|
| Project name | REPAIRROOT |
| Product category | Digital Product Passport Platform |
| Architecture | Modular Monolith |
| Backend | Java, Spring Boot |
| Frontend | Next.js, React, TypeScript |
| Database | PostgreSQL |
| Identity infrastructure | Keycloak |
| Integrity mechanism | SHA-256 hash chain |
| API architecture | Versioned REST API |
| Containerization | Docker |
| Local orchestration | Docker Compose |
| API base path | `/api/v1` |
| API port | `8080` |
| Web port | `3000` |
| Identity server port | `8081` |

---

## ◈ 03 — System Architecture

```mermaid
flowchart TB

    subgraph USERS["HUMAN INTERACTION LAYER"]
        CUSTOMER["Customer"]
        TECH["Technician"]
        MANUFACTURER["Manufacturer"]
        ADMIN["Platform Administrator"]
    end

    subgraph PRESENTATION["PRESENTATION LAYER"]
        WEB["Next.js Web Application"]
        UI["React + TypeScript"]
    end

    subgraph IDENTITY["IDENTITY INFRASTRUCTURE"]
        KC["Keycloak Identity Server"]
    end

    subgraph APPLICATION["APPLICATION LAYER"]
        API["Spring Boot REST API"]
        PRODUCT["Product Domain"]
        REPAIR["Repair Domain"]
        SHARED["Shared Configuration"]
    end

    subgraph PERSISTENCE["DATA LAYER"]
        DB[("PostgreSQL")]
        HASH["SHA-256 Hash Chain"]
    end

    CUSTOMER --> WEB
    TECH --> WEB
    MANUFACTURER --> WEB
    ADMIN --> WEB

    WEB --> UI
    UI --> API
    UI -. Identity infrastructure .-> KC

    API --> PRODUCT
    API --> REPAIR
    API --> SHARED

    PRODUCT --> DB
    REPAIR --> DB
    REPAIR --> HASH
    HASH --> DB
```

### Architecture principles

| Principle | Engineering approach |
|---|---|
| Simplicity | Modular monolith |
| Consistency | Transactional database operations |
| Integrity | Hash-linked repair records |
| Concurrency | Pessimistic product-level locking |
| Maintainability | Domain-oriented packages |
| Extensibility | Versioned REST endpoints |
| Portability | Containerized development environment |

---

## ◈ 04 — Product Lifecycle Workflow

```mermaid
flowchart TD

    A(["Physical Product"]) --> B["Create Product Identity"]
    B --> C["Persist Product Record"]
    C --> D["Retrieve Product Passport"]

    D --> E{"Repair Required?"}

    E -->|No| F["Continue Product Lifecycle"]
    E -->|Yes| G["Submit Repair Information"]

    G --> H["Validate Request"]
    H --> I["Lock Product Record"]
    I --> J["Retrieve Previous Repair"]
    J --> K["Calculate SHA-256 Hash"]
    K --> L["Persist Repair Record"]

    L --> M["Update Repair History"]
    M --> N["Verify Hash Chain"]

    N --> O{"Integrity Valid?"}

    O -->|Yes| P["Integrity Verified"]
    O -->|No| Q["Integrity Failure Detected"]

    F --> D
    P --> D
```

---

## ◈ 05 — Core Capabilities

### Implemented and tested foundation

| Capability | Description | Status |
|---|---|---|
| Product registration | Create product records | Implemented |
| Product listing | Retrieve product collections | Implemented |
| Product details | Retrieve product by UUID | Implemented |
| Repair submission | Append repair records | Implemented |
| Repair timeline | Retrieve chronological repair history | Implemented |
| SHA-256 hashing | Generate deterministic record hashes | Implemented |
| Chain verification | Validate hashes and previous-record links | Implemented |
| Concurrent append protection | Lock product rows during append operations | Implemented |
| REST API | Versioned `/api/v1` endpoints | Implemented |
| PostgreSQL persistence | Relational database integration | Implemented |
| Docker environment | Local multi-service environment | Implemented |
| Health monitoring | Spring Boot Actuator health endpoint | Implemented |

### Planned platform expansion

| Capability | Intended outcome |
|---|---|
| Ownership transfers | Track product ownership changes |
| Component provenance | Maintain component-level history |
| Warranty intelligence | Track warranty eligibility and coverage |
| Maintenance intelligence | Generate maintenance recommendations |
| Technician verification | Verify service-provider identities |
| Secure evidence storage | Attach protected repair documentation |
| Offline synchronization | Support disconnected repair workflows |
| Conflict-aware synchronization | Resolve concurrent offline updates |
| Role-based access | Separate customer, technician, manufacturer, and admin permissions |
| External audit anchoring | Strengthen integrity beyond the database |

---

## ◈ 06 — Tamper-Evident Repair History

REPAIRROOT uses a SHA-256 hash-linked record structure.

Each repair record stores a reference to the previous repair record's hash. This creates a verifiable sequence of records for each product.

```mermaid
flowchart LR

    A["Repair Record 01"]
    B["Repair Record 02"]
    C["Repair Record 03"]
    D["Repair Record 04"]

    A -->|"Previous Hash"| B
    B -->|"Previous Hash"| C
    C -->|"Previous Hash"| D

    A --> H1["Hash 01"]
    B --> H2["Hash 02"]
    C --> H3["Hash 03"]
    D --> H4["Hash 04"]

    style A fill:#102A43,color:#FFFFFF,stroke:#00B8A9
    style B fill:#102A43,color:#FFFFFF,stroke:#00B8A9
    style C fill:#102A43,color:#FFFFFF,stroke:#00B8A9
    style D fill:#102A43,color:#FFFFFF,stroke:#00B8A9
```

### Verification process

1. Check the expected genesis reference of the first record.
2. Verify each record references the previous record's hash.
3. Recalculate each record hash.
4. Compare calculated and stored hashes.
5. Report whether the chain is internally consistent.

### Security boundary

**Hash-chain verification proves record integrity, not factual truth.**

It can detect modifications to records and broken links. It does not independently prove that a repair statement is truthful, nor does it prevent a privileged database attacker from rewriting an entire chain.

External immutable anchoring, stronger authorization, and production security controls remain important future improvements.

---

## ◈ 07 — API Reference

**Base URL**

```text
http://localhost:8080/api/v1
```

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/products` | Register a product |
| `GET` | `/products` | Retrieve product collection |
| `GET` | `/products/{id}` | Retrieve product details |
| `POST` | `/products/{productId}/repairs` | Append a repair record |
| `GET` | `/products/{productId}/repairs` | Retrieve repair timeline |
| `GET` | `/products/{productId}/repairs/verify` | Verify repair-chain integrity |

### Repair submission sequence

```mermaid
sequenceDiagram
    actor Client
    participant API as Spring Boot API
    participant Service as Repair Service
    participant DB as PostgreSQL
    participant Hash as HashChain

    Client->>API: Submit repair request
    API->>API: Validate request
    API->>Service: Append repair
    Service->>DB: Lock product row
    Service->>DB: Read previous repair
    Service->>Hash: Calculate SHA-256
    Hash-->>Service: Return hash
    Service->>DB: Save repair record
    DB-->>Service: Persisted record
    Service-->>API: Repair response
    API-->>Client: HTTP 201 Created
```

---

## ◈ 08 — Technology Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Programming language | Java 21 target | Backend development |
| Application framework | Spring Boot 3.4.4 | REST application |
| Persistence framework | Spring Data JPA | Database operations |
| ORM | Hibernate | Object-relational mapping |
| Validation | Jakarta Bean Validation | Input validation |
| Database | PostgreSQL 16 | Persistent storage |
| Integrity | SHA-256 | Hash-linked repair records |
| Web framework | Next.js 15 | Web application |
| UI library | React | Component-based interface |
| Frontend language | TypeScript | Type-safe development |
| Identity infrastructure | Keycloak 26.8.2 | Identity server foundation |
| Containerization | Docker | Application packaging |
| Orchestration | Docker Compose | Local service orchestration |
| Testing | JUnit 5 | Backend testing |
| Integration testing | H2 / PostgreSQL | Persistence verification |

---

## ◈ 09 — Testing and Verification

Testing is an essential part of REPAIRROOT's engineering foundation.

### Verified results

| Test area | Verification performed | Result |
|---|---|---|
| HashChain unit tests | Deterministic hashing and integrity behavior | Passed |
| Repair service tests | Repair verification scenarios | Passed |
| Concurrency integration test | Concurrent append behavior | Passed |
| Maven test suite | 9 tests, 0 failures, 0 errors, 0 skipped | Passed |
| Maven packaging | Backend package build | Passed |
| PostgreSQL API workflow | Product and repair operations | Verified |
| Concurrent PostgreSQL requests | 8 simultaneous repair submissions | Verified |
| Record tampering experiment | Modified record detected | Verified |
| Previous-hash tampering | Broken chain detected | Verified |
| API health check | Spring Boot Actuator | Healthy |
| Frontend HTTP check | Local web application | HTTP 200 |
| Frontend production build | Next.js build | Passed |

### Testing boundaries

These results describe the tests and experiments actually performed. They do not establish complete production security, scalability, disaster recovery, or full end-to-end user workflow coverage.

---

## ◈ 10 — Project Structure

```text
REPAIRROOT/
│
├── apps/
│   │
│   ├── api/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/repairroot/
│   │   │   │   │   ├── product/
│   │   │   │   │   ├── repair/
│   │   │   │   │   └── shared/
│   │   │   │   │
│   │   │   │   └── resources/
│   │   │   │       └── application.yml
│   │   │   │
│   │   │   └── test/
│   │   │       └── java/com/repairroot/
│   │   │
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   └── web/
│       ├── src/
│       ├── public/
│       ├── package.json
│       └── Dockerfile
│
├── docs/
│   ├── architecture.md
│   └── security.md
│
├── infra/
│   └── docker-compose.yml
│
├── .env.example
├── .gitignore
└── README.md
```

---

## ◈ 11 — Local Development

### Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/akankshad1712/REPAIRROOT.git
cd REPAIRROOT
```

### 2. Configure environment

Create a local `.env` file using `.env.example` as a template.

Configure strong local PostgreSQL and Keycloak credentials.

**Never commit `.env` or real credentials to GitHub.**

### 3. Start the platform

```bash
docker compose --env-file .env -f infra/docker-compose.yml up --build -d
```

### 4. Check running services

```bash
docker compose --env-file .env -f infra/docker-compose.yml ps
```

### 5. Check API health

```bash
curl http://localhost:8080/actuator/health
```

### 6. Open local services

| Service | URL |
|---|---|
| Web application | http://localhost:3000 |
| Backend API | http://localhost:8080 |
| API health | http://localhost:8080/actuator/health |
| Keycloak | http://localhost:8081 |

### 7. Run backend tests

```bash
cd apps/api
mvn clean test
```

---

## ◈ 12 — Security Engineering

| Security area | Current position |
|---|---|
| Database persistence | Implemented |
| Request validation | Implemented |
| Transactional repair append | Implemented |
| Product-level concurrency locking | Implemented |
| Hash-chain integrity verification | Implemented |
| Keycloak infrastructure | Configured for local development |
| API JWT enforcement | Integration not yet verified |
| Role-based authorization | Not yet verified as implemented |
| Product ownership authorization | Planned |
| Rate limiting | Planned |
| External audit anchoring | Planned |
| Production secrets management | Required before deployment |

### Security principles

- Minimize sensitive data collection.
- Protect customer and repair information.
- Separate authentication from authorization.
- Validate external input.
- Preserve auditability.
- Avoid claiming cryptographic guarantees beyond the implemented design.

---

## ◈ 13 — Engineering Roadmap

```mermaid
flowchart TD

    A["01 · Product Identity"] --> B["02 · Repair Integrity"]
    B --> C["03 · Identity and Authorization"]
    C --> D["04 · Ownership and Provenance"]
    D --> E["05 · Warranty and Maintenance"]
    E --> F["06 · Evidence and Offline Sync"]
    F --> G["07 · Reliability and Security"]
    G --> H["08 · Production Readiness"]
    H --> I(["Release"])

    style A fill:#087E8B,color:#FFFFFF
    style B fill:#087E8B,color:#FFFFFF
    style I fill:#166534,color:#FFFFFF
```

| Phase | Engineering focus | Intended outcome |
|---|---|---|
| 01 | Product identity | Reliable product records |
| 02 | Repair integrity | Tamper-evident repair history |
| 03 | Identity | Secure authentication and authorization |
| 04 | Provenance | Ownership and component history |
| 05 | Intelligence | Warranty and maintenance workflows |
| 06 | Synchronization | Secure evidence and offline workflows |
| 07 | Reliability | Observability and performance testing |
| 08 | Release | Deployment and operational readiness |

---

## ◈ 14 — Engineering Principles

| Principle | Application |
|---|---|
| Separation of concerns | Controller, service, repository layers |
| Domain-oriented design | Product and repair boundaries |
| Data integrity | Hash-linked repair records |
| Concurrency safety | Pessimistic locking |
| API evolution | Versioned REST endpoints |
| Maintainability | Modular monolith |
| Testability | Unit and integration tests |
| Operational awareness | Health monitoring |
| Security by design | Explicit hardening roadmap |

---

## ◈ 15 — Who REPAIRROOT Is Built For

| Audience | Potential value |
|---|---|
| Customers | Understand product and repair history |
| Technicians | Maintain structured service records |
| Manufacturers | Improve lifecycle traceability |
| Retailers | Support product identity workflows |
| Service centres | Standardize repair documentation |
| Engineering teams | Build reliable lifecycle services |
| Product managers | Explore product transparency |
| Sustainability teams | Establish lifecycle reporting foundations |
| AI systems | Consume structured lifecycle data for future intelligence workflows |

### Human + AI vision

REPAIRROOT is designed around a human-centred lifecycle data foundation.

Future AI-powered capabilities could include:

- Predictive maintenance recommendations.
- Repair-pattern analysis.
- Lifecycle anomaly detection.
- Product reliability insights.
- Structured service-data intelligence.

**These AI capabilities are future opportunities, not claims of currently implemented features.**

---

## ◈ 16 — Project Ownership

<div align="center">

### AKANKSHA DESHMUKH

**Software Engineer · Backend Systems · Product Engineering**

[![GitHub](https://img.shields.io/badge/GitHub-akankshad1712-181717?style=for-the-badge&logo=github)](https://github.com/akankshad1712)

[![Email](https://img.shields.io/badge/Email-akankshadeshmukh308%40gmail.com-EA4335?style=for-the-badge&logo=gmail&logoColor=white)](mailto:akankshadeshmukh308@gmail.com)

**Repository:** [github.com/akankshad1712/REPAIRROOT](https://github.com/akankshad1712/REPAIRROOT)

</div>

---

## ◈ 17 — Project Status

REPAIRROOT has an implemented and tested backend foundation for product registration, product retrieval, repair history, and SHA-256 hash-chain integrity verification.

Identity integration, authorization, ownership management, component provenance, warranty intelligence, maintenance workflows, offline synchronization, and production hardening require further implementation and verification.

The engineering objective extends beyond storing product information.

**It is about creating a reliable foundation for trust throughout the lifecycle of physical products.**

---

<div align="center">

# REPAIRROOT

### TRUST SHOULD TRAVEL WITH THE PRODUCT.

**Built with engineering discipline. Designed for lifecycle transparency.**

© 2026 Akanksha Deshmukh · All rights reserved.

</div>
