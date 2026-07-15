# Architecture Overview

## System Context

The Irish Energy Dashboard is an event-driven microservices system that monitors the Republic of Ireland electricity grid using publicly available EirGrid Smart Grid Dashboard data.

## Component Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        External                                  │
│  EirGrid Smart Grid Dashboard API (smartgriddashboard.com)      │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP (5-min poll)
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  energy-ingest-service                                           │
│  - EirGridApiClient (WebClient)                                  │
│  - EirGridResponseMapper                                         │
│  - Scheduled poller                                              │
└────────────────────────────┬────────────────────────────────────┘
                             │ publish
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  Apache Kafka                                                    │
│  Topics: energy-readings | energy-analytics | energy-alerts      │
└───────┬─────────────────────────────────────┬───────────────────┘
        │ consume                             │ consume
        ▼                                     ▼
┌───────────────────────┐           ┌───────────────────────┐
│  analytics-service   │           │  alert-service         │
│  - Persist readings  │           │  - AlertRuleEngine     │
│  - AnalyticsCalculator│          │  - Auto-resolve alerts │
│  - Publish analytics │           │  - Persist alerts      │
└───────────┬───────────┘           └───────────┬───────────┘
            │                                   │
            └──────────────┬────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│  PostgreSQL                                                      │
│  Tables: energy_readings, energy_analytics, energy_alerts        │
└────────────────────────────┬────────────────────────────────────┘
                             │ read
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  dashboard-api (REST)                                            │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│  frontend (React + Vite + Chart.js)                              │
└─────────────────────────────────────────────────────────────────┘
```

## Event Flow

1. **Ingest** polls four EirGrid areas (`demandactual`, `generationactual`, `windactual`, `fuelmix`) plus generation stats, normalises into `EnergyReading`, publishes to `energy-readings`.
2. **Analytics** consumes readings, deduplicates by timestamp, persists to PostgreSQL, computes daily average / peak / rolling average, publishes `EnergyAnalytics`.
3. **Alert** consumes readings, evaluates three rules (low renewable, high demand, demand spike), creates or resolves alerts in PostgreSQL, publishes `EnergyAlert` events.
4. **Dashboard API** serves read-only REST endpoints from PostgreSQL.
5. **Frontend** polls the API every 60 seconds and renders metrics, charts, and alert cards.

## Design Decisions

| Decision | Rationale |
|----------|-----------|
| Maven multi-module monorepo | Shared `common` module avoids duplicate domain models |
| JSON Kafka serialisation | Simplicity for portfolio project; no Schema Registry needed |
| Single PostgreSQL instance | Adequate for local dev; services share schema owned by analytics Flyway |
| KRaft Kafka | Eliminates Zookeeper dependency for simpler Docker Compose |
| ROI region default | Matches user requirement; configurable via env var |
| 5-minute poll interval | Balances freshness with responsible API usage |

## Layered Architecture (per service)

Each Java service follows:

- `domain` — pure business logic (calculators, rule engines)
- `application` — use cases orchestrating domain + infrastructure
- `infrastructure` — Kafka, JPA, HTTP clients, schedulers
- `presentation` — REST controllers (dashboard-api only)

## Alert Rules

| Rule | Condition | Severity |
|------|-----------|----------|
| LOW_RENEWABLE | renewable % < 30 | WARNING |
| HIGH_DEMAND | demand > 5000 MW | WARNING |
| DEMAND_SPIKE | demand increase > 15% vs previous reading within 10 min | CRITICAL |

Alerts auto-resolve when their triggering condition clears.
