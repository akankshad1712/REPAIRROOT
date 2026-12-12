# REPAIRROOT
**The Trust Infrastructure for Physical Products**

REPAIRROOT gives every physical product a portable digital passport and an append-only, tamper-evident repair history. This repository is a runnable, production-minded MVP foundation—not a claim that a global repair network or legal certification already exists.

## Product principles
- **Product-first identity:** records belong to the product, not to one repair shop's database.
- **Append-only service history:** repair events are added; existing events are never edited in place.
- **Tamper evidence:** each event contains a SHA-256 hash linked to the previous event for that product.
- **Privacy by design:** expose only the minimum product and service information needed for a workflow.
- **Interoperability:** versioned REST APIs and portable JSON data.
- **Graceful evolution:** modular monolith first; extract services only when scale and team boundaries justify it.

## Architecture
```mermaid
flowchart TB
  U[Customer / Technician] --> W[Next.js Web App]
  W --> A[Spring Boot REST API]
  A --> P[(PostgreSQL)]
  A --> R[(Redis - optional cache)]
  A --> O[Outbox / future integrations]
  A --> H[Hash-linked repair history]
```

The backend is deliberately a **modular monolith**. A well-bounded deployable is easier to operate and secure than premature microservices. The repair-history hash chain provides tamper evidence, not absolute immutability: a privileged attacker who can rewrite the entire database and recompute every hash could still alter history. Production deployments should anchor periodic chain roots in an independent trust domain.

## Repository layout
```text
repairroot/
├── apps/
│   ├── api/                 # Java 21, Spring Boot, PostgreSQL
│   └── web/                 # Next.js, React, TypeScript
├── infra/
│   └── docker-compose.yml
├── docs/
│   ├── architecture.md
│   ├── security.md
│   └── roadmap.md
├── .env.example
└── README.md
```

## Run locally
Requirements: Docker Desktop, Java 21 + Maven (for running API outside Docker), Node.js 20+ (for running web outside Docker).

```bash
cp .env.example .env
docker compose -f infra/docker-compose.yml up --build
```
- Web: http://localhost:3000
- API: http://localhost:8080
- Health: http://localhost:8080/actuator/health

For local development without Docker:
```bash
# terminal 1: PostgreSQL must be available; set DB_* environment variables
cd apps/api && mvn spring-boot:run

# terminal 2
cd apps/web && npm install && npm run dev
```

## Core API
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/products` | List registered products |
| POST | `/api/v1/products` | Register a product |
| GET | `/api/v1/products/{id}` | Read product passport |
| GET | `/api/v1/products/{id}/repairs` | Read repair timeline |
| POST | `/api/v1/products/{id}/repairs` | Append a repair event |

Example product:
```json
{
  "serialNumber": "ACME-WM-2026-0001",
  "name": "Front Load Washing Machine",
  "brand": "Acme",
  "model": "WashPro 8"
}
```

Example repair:
```json
{
  "technicianName": "Ravi Kumar",
  "diagnosis": "Drain pump obstruction",
  "workPerformed": "Cleaned filter and tested drain cycle",
  "parts": ["Drain filter"]
}
```

## Engineering quality gates
```bash
cd apps/api && mvn test
cd apps/web && npm install && npm run lint
```

## Important production gaps
Before handling real customers or warranty decisions, add identity verification, role-based authorization, consent and data-retention workflows, rate limiting, audit export, signed technician credentials, independent hash-root anchoring, observability, backups/restore drills, penetration testing, and jurisdiction-specific privacy/legal review. Do not store payment card data in REPAIRROOT.
