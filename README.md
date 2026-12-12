<div align="center">

# ◈ REPAIRROOT
### THE TRUST INFRASTRUCTURE FOR PHYSICAL PRODUCTS

**Every product has a story. Every repair deserves proof. Every lifecycle deserves trust.**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![Keycloak](https://img.shields.io/badge/Keycloak-26.8.2-4D4D4D?style=for-the-badge&logo=keycloak&logoColor=white)](https://www.keycloak.org/)
[![Next.js](https://img.shields.io/badge/Next.js-15-000000?style=for-the-badge&logo=nextdotjs&logoColor=white)](https://nextjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-Enabled-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)

<br/>

**PRODUCT IDENTITY · REPAIR INTELLIGENCE · TAMPER-EVIDENT HISTORY · LIFECYCLE TRUST**

[Architecture](#-system-architecture) ·
[Features](#-core-capabilities) ·
[Technology](#-technology-stack) ·
[Testing](#-testing--verification) ·
[Setup](#-local-development) ·
[Roadmap](#-engineering-roadmap)

</div>

---

## ◈ 01 — THE VISION

REPAIRROOT is a digital product passport platform designed to establish a trusted, structured, and verifiable history for physical products.

Traditional product records are fragmented across manufacturers, retailers, service centres, technicians, and customers.

REPAIRROOT introduces a unified product identity and a tamper-evident repair history, creating a foundation for transparent product lifecycle management.

### The problem

| Industry challenge | REPAIRROOT approach |
|---|---|
| Fragmented product records | Persistent digital product identity |
| Unverified repair history | SHA-256 hash-linked repair records |
| Limited lifecycle transparency | Structured product history |
| Difficult repair verification | Dedicated chain-integrity verification |
| Disconnected service workflows | Versioned REST API |
| Unreliable concurrent updates | Transactional database locking |

### The mission

> Build trust into the entire lifecycle of a physical product—from its identity to its repair history and beyond.

---

## ◈ 02 — PLATFORM AT A GLANCE

| Dimension | Current implementation |
|---|---|
| Project | REPAIRROOT |
| Category | Digital Product Passport / Lifecycle Platform |
| Architecture | Modular Monolith |
| Backend | Java + Spring Boot |
| Frontend | Next.js + React + TypeScript |
| Database | PostgreSQL |
| Identity infrastructure | Keycloak |
| API design | Versioned REST API |
| Integrity mechanism | SHA-256 hash chain |
| Deployment foundation | Docker Compose |
| API base path | `/api/v1` |
| API port | `8080` |
| Web port | `3000` |
| Identity port | `8081` |

<sub>Technology versions above describe the project configuration and development environment. They do not imply that every listed integration is production-ready.</sub>

---

## ◈ 03 — SYSTEM ARCHITECTURE

```mermaid
flowchart TB

    subgraph USERS["HUMAN INTERACTION LAYER"]
        CUSTOMER["Customer"]
        TECH["Technician"]
        MANUFACTURER["Manufacturer"]
        ADMIN["Platform Administrator"]
    end

    subgraph FRONTEND["PRESENTATION LAYER"]
        WEB["Next.js Web Application"]
        UI["React + TypeScript UI"]
    end

    subgraph IDENTITY["IDENTITY INFRASTRUCTURE"]
        KC["Keycloak Identity Server"]
    end

    subgraph BACKEND["APPLICATION LAYER"]
        API["Spring Boot REST API"]
        PRODUCT["Product Domain"]
        REPAIR["Repair Domain"]
        SHARED["Shared Configuration"]
    end

    subgraph DATA["PERSISTENCE LAYER"]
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
