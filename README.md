# Capital Markets Allocation Engine

A backend system for managing capital markets offerings — IPOs, private placements, and secondary offerings — where investors submit allocation requests and available supply is distributed pro-rata when an offering is oversubscribed.

## Overview

Instead of a simple first-come-first-served booking model, this engine reflects how real capital markets subscriptions work: investors submit binding allocation requests during an offering window, and when total demand exceeds available supply, each investor receives a proportionally scaled-down allocation rather than being turned away outright.

## Features

- **Multiple offering types** — IPO, private placement, and secondary offering, each with type-specific rules (e.g. minimum investment thresholds for private placements)
- **Pro-rata allocation** — automatic proportional scaling when an offering is oversubscribed
- **Role-based access** — separate flows for investors (submit requests) and issuers (create/manage offerings)
- **Concurrency-safe closing** — optimistic locking ensures an offering's allocation calculation runs exactly once, even under concurrent close attempts

## Tech Stack

- **Java 17+**
- **Spring Boot** — REST API
- **Spring Data JPA** — persistence layer
- **H2** — in-memory database for local development (swappable for PostgreSQL)
- **Gradle** — build tool

## Getting Started

### Prerequisites

- JDK 17 or higher
- Git

### Running locally

```bash
git clone https://github.com/meryemarroussi/capital-markets-allocation-engine.git
cd capital-markets-allocation-engine
./gradlew bootRun
```

The API will be available at `http://localhost:8080`.

### Running tests

```bash
./gradlew test
```

## API Overview

| Method & Path | Role | Description |
|---|---|---|
| `GET /offerings` | Investor | List open offerings |
| `GET /offerings/{id}` | Investor | View offering details and remaining supply |
| `POST /offerings` | Issuer | Create a new offering |
| `POST /offerings/{id}/close` | Issuer | Close an offering and trigger pro-rata allocation |
| `POST /offerings/{id}/allocation-requests` | Investor | Submit an allocation request |
| `GET /offerings/{id}/allocation-requests` | Issuer | View all requests for an offering |
| `GET /me/allocation-requests` | Investor | View own requests and final allocations |

## Project Structure

```
com.investment.capitalmarketsallocationengine
├── offering/       # Offering entity, repository, service, controller
├── investor/       # Investor entity, repository, service, controller
├── allocation/     # AllocationRequest entity, repository, service, controller
└── CapitalMarketsAllocationEngineApplication.java
```

## Roadmap

Out of scope for v1, planned for later:

- Real payment processing / settlement
- KYC/AML and accredited investor verification
- Secondary market trading after allocation
- Email notifications

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.