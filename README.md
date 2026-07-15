# Irish Energy Price & Usage Dashboard

A portfolio-quality, event-driven dashboard that ingests real-time Irish electricity grid data from EirGrid, streams events through Apache Kafka, stores historical metrics in PostgreSQL, and displays a modern monitoring UI.

## Architecture

```mermaid
flowchart LR
    EirGrid[EirGrid API] --> Ingest[energy-ingest-service]
    Ingest --> Kafka[(Kafka)]
    Kafka --> Analytics[analytics-service]
    Kafka --> Alert[alert-service]
    Analytics --> DB[(PostgreSQL)]
    Alert --> DB
    DB --> API[dashboard-api]
    API --> UI[React Dashboard]
```

### Services

| Service | Port | Responsibility |
|---------|------|----------------|
| energy-ingest-service | 8081 | Polls EirGrid API every 5 min, publishes `energy-readings` |
| analytics-service | 8082 | Consumes readings, computes analytics, stores history |
| alert-service | 8083 | Evaluates alert rules, publishes `energy-alerts` |
| dashboard-api | 8080 | REST API for the frontend |
| frontend | 3000 | React dashboard with charts and alerts |

### Kafka Topics

- `energy-readings` — normalised grid readings
- `energy-analytics` — computed analytics snapshots
- `energy-alerts` — triggered and resolved alerts

## Quick Start

**Prerequisites:** Docker Engine and Docker Compose

### Install Docker Compose (Ubuntu/Debian)

If `docker compose` fails with "unknown command", install the Compose plugin:

```bash
sudo apt update && sudo apt install -y docker-compose-v2
```

### Start the stack

```bash
# Option A — helper script (auto-detects docker compose vs docker-compose)
./scripts/start.sh

# Option B — directly (BuildKit recommended for faster Maven builds)
DOCKER_BUILDKIT=1 docker compose up --build

# Option C — older standalone binary
docker-compose up --build
```

**Build taking too long or timing out?** The Docker build downloads Maven dependencies on first run (~2–5 min with a good connection). If a build fails with `Read timed out`, retry:

```bash
DOCKER_BUILDKIT=1 docker compose build --no-cache energy-ingest
DOCKER_BUILDKIT=1 docker compose up --build
```

Or build JARs locally and skip the in-container Maven step:

```bash
mvn package -DskipTests
DOCKER_BUILDKIT=1 docker compose up --build
```

Open the dashboard at [http://localhost:3000](http://localhost:3000).

The first data point appears after the initial EirGrid poll (~10 seconds after ingest starts, then every 5 minutes).

## API Examples

```bash
# Current grid status
curl http://localhost:8080/api/v1/status/current

# Recent readings (last 24 hours)
curl "http://localhost:8080/api/v1/readings/recent?hours=24"

# Analytics summary
curl http://localhost:8080/api/v1/analytics/summary

# Active alerts
curl http://localhost:8080/api/v1/alerts/active

# Latest fuel mix
curl http://localhost:8080/api/v1/fuel-mix/latest
```

## Local Development (without Docker)

### Infrastructure

```bash
# Requires Docker Compose (see Quick Start for install instructions)
docker compose up postgres kafka -d
# or: docker-compose up postgres kafka -d
```

### Backend

```bash
mvn package -DskipTests
java -jar energy-ingest-service/target/*.jar &
java -jar analytics-service/target/*.jar &
java -jar alert-service/target/*.jar &
java -jar dashboard-api/target/*.jar &
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `INGEST_POLL_INTERVAL_MS` | `300000` | Poll interval (5 min) |
| `INGEST_REGION` | `ROI` | EirGrid region |
| `ALERT_RENEWABLE_THRESHOLD` | `30` | Low renewable % alert |
| `ALERT_DEMAND_THRESHOLD` | `5000` | High demand alert (MW) |
| `ALERT_SPIKE_PERCENT` | `15` | Demand spike threshold % |
| `ANALYTICS_ROLLING_WINDOW` | `12` | Rolling average window (readings) |

## Data Source

Grid data is sourced from the [EirGrid Smart Grid Dashboard](https://www.smartgriddashboard.com/) JSON service. This is an unofficial integration — please poll responsibly (default: every 5 minutes with 500ms delay between area requests).

Data includes demand, generation, wind output, and fuel mix for the Republic of Ireland (ROI). Solar generation is not reported separately by EirGrid and is shown as zero.

## Tech Stack

- **Java 21** + **Spring Boot 3.3**
- **Apache Kafka** (KRaft mode)
- **PostgreSQL 16**
- **React 18** + **Vite** + **Chart.js**
- **Docker Compose**

## Project Structure

```
├── common/                  # Shared domain models and Kafka constants
├── energy-ingest-service/   # EirGrid API polling and Kafka producer
├── analytics-service/       # Analytics computation and persistence
├── alert-service/           # Alert rule engine
├── dashboard-api/           # REST API
├── frontend/                # React dashboard
├── architecture/            # Architecture documentation
└── docker-compose.yml
```

## Future Enhancements

- WebSocket live updates
- Kafka Streams for real-time aggregations
- Demand forecasting
- CSV data export
- Prometheus metrics + Grafana dashboards
- AWS deployment with Terraform and Kubernetes

## License

MIT — portfolio demonstration project.
