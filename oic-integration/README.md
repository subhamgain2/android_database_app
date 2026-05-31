# Oracle Integration Cloud (OIC) — End-to-End Integration Project

End-to-end reference implementation for **event-driven** and **API-based** integrations with Oracle Integration Cloud. Includes mock ERP/CRM systems, OpenAPI contracts, connection templates, integration flow specifications, XSLT mappings, and runnable E2E tests.

## Architecture

```mermaid
flowchart LR
  subgraph sources [Source Systems]
    ERP[Mock ERP Service]
    Fusion[Oracle Fusion Cloud ERP]
  end
  subgraph oic [Oracle Integration Cloud]
    EVT[Order Event Integration]
    SCH[Scheduled Reconcile]
    API[Customer Lookup API]
    FINT[Fusion Order to CRM]
  end
  subgraph targets [Target Systems]
    CRM[Mock CRM Service]
    FusionCX[Fusion CX CRM]
  end
  ERP -->|REST webhook / poll| EVT
  Fusion -->|REST / Business Events| FINT
  EVT -->|REST invoke| CRM
  FINT -->|FUSION_CRM_REST| FusionCX
  SCH -->|GET orders| ERP
  SCH -->|PUT customers| CRM
  API -->|GET customer| CRM
  Client[External Client] -->|REST| API
```

## Integrations

| Integration | Pattern | Trigger | Actions |
|-------------|---------|---------|---------|
| **order-to-crm-sync** | App-driven orchestration | REST (order webhook from ERP) | Map order → customer, invoke CRM `POST /customers` |
| **scheduled-customer-reconcile** | Scheduled | Every 15 min (configurable) | Poll ERP orders, upsert CRM customers |
| **rest-customer-lookup** | API-first | REST inbound on OIC | Lookup CRM by email, return customer JSON |
| **fusion-order-to-crm-sync** | Scheduled | Poll Fusion Order Hub | Map order → Fusion CX account |
| **fusion-event-order-to-crm** | Fusion business event | Sales Order Created | Get order, upsert CRM account |

## Oracle Fusion Cloud connections

| Connection template | Purpose |
|---------------------|---------|
| `fusion-erp-rest-connection.json` | FSCM REST (sales orders) |
| `fusion-crm-rest-connection.json` | CRM REST (accounts) |
| `fusion-applications-adapter-connection.json` | Native Fusion ERP adapter |
| `fusion-business-events-connection.json` | Order created event trigger |

Setup guide: [docs/fusion-connection-setup.md](docs/fusion-connection-setup.md)

## Quick start (local)

### 1. Start mock services

```bash
cd oic-integration/mock-services
./gradlew bootRun
```

Services listen on **http://localhost:8080** (ERP + CRM + Fusion REST mock + event publisher).

```bash
./scripts/fusion-e2e-test.sh   # Fusion Order Hub + CRM paths
```

### 2. Run E2E without OIC (simulates OIC flow)

```bash
cd oic-integration
./scripts/e2e-test.sh
```

### 3. Wire to Oracle Integration Cloud

1. Import OpenAPI definitions from `openapi/` into OIC REST connections.
2. Create connections using templates in `connections/`.
3. Build integrations following `integrations/*/integration-spec.json` and `docs/oic-setup.md`.
4. Set ERP `OIC_WEBHOOK_URL` to your OIC integration invoke URL (see setup guide).

```bash
export OIC_WEBHOOK_URL="https://<tenant>.integration.ocp.oraclecloud.com/ic/api/integration/v1/flows/rest/ORDER_TO_CRM/1.0/orders"
./scripts/simulate-order-event.sh
```

## Project layout

```
oic-integration/
├── openapi/              # REST contracts for ERP, CRM, OIC inbound
├── connections/          # OIC connection property templates
├── integrations/         # Flow specs (build these in OIC Designer)
├── mappings/             # XSLT samples for map activities
├── mock-services/        # Spring Boot ERP + CRM + events
├── scripts/              # E2E and simulation scripts
└── docs/                 # Architecture and OIC setup
```

## Requirements

- Java 17+ (mock services)
- Docker (optional, `docker compose up`)
- Oracle Integration Cloud Gen3 tenant (for cloud deployment)

## License

Reference sample — adapt for your Oracle Cloud tenancy and security policies.
