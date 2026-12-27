# Capital Markets Allocation Engine

A backend system for managing capital markets offerings — IPOs, private placements, and secondary offerings — where investors submit allocation requests and available supply is distributed pro-rata when an offering is oversubscribed.

## Overview

Instead of a simple first-come-first-served booking model, this engine reflects how real capital markets subscriptions work: investors submit binding allocation requests during an offering window, and when total demand exceeds available supply, each investor receives a proportionally scaled-down allocation rather than being turned away outright.

## Features

- **Multiple offering types** — IPO, private placement, and secondary offering, each with type-specific rules (e.g. minimum investment thresholds for private placements)
- **Pro-rata allocation** — automatic proportional scaling when an offering is oversubscribed
- **Whole-share allocation** — allocations are rounded down to whole shares, and leftover shares are recorded on the offering
- **Concurrency-safe closing and submitting** — pessimistic locking ensures the allocation calculation runs exactly once and that no accepted request is ever left out of it, even under concurrent calls

## Tech Stack

- **Java 25**
- **Spring Boot** — REST API
- **Spring Data JPA** — persistence layer
- **H2** — in-memory database for local development (swappable for PostgreSQL)
- **Gradle** — build tool

## Getting Started

### Prerequisites

- JDK 25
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

| Method & Path | Description |
|---|---|
| `POST /investors` | Create an investor |
| `GET /investors/{id}` | Get an investor |
| `GET /investors/{id}/allocation-requests` | View an investor's requests and final allocations |
| `GET /offerings` | List open offerings |
| `GET /offerings/{id}` | View offering details |
| `POST /offerings` | Create a new offering |
| `POST /offerings/{id}/close` | Close an offering and trigger pro-rata allocation |
| `POST /offerings/{id}/allocation-requests` | Submit an allocation request |
| `GET /offerings/{id}/allocation-requests` | View all requests for an offering |

## Project Structure

```
com.investment.capital_markets_allocation_engine
├── offering/       # Offering entity and subclasses, closing logic, repository, service, controller
├── investor/       # Investor entity, repository, service, controller
├── allocation/     # AllocationRequest entity, repository, service, controller
├── common/         # Global exception handling
└── CapitalMarketsAllocationEngineApplication.java
```

## Roadmap

Out of scope for v1, planned for later:

- JWT authentication with investor and issuer roles (not implemented yet — all endpoints are currently open)
- Enforce the offering's opening and closing dates
- Real payment processing / settlement
- KYC/AML and accredited investor verification
- Secondary market trading after allocation
- Email notifications

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.