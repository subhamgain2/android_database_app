# OIC Setup Guide

Step-by-step to recreate this project in **Oracle Integration Cloud Gen3**.

## 1. Connections

Create REST connections from templates in `connections/`:

| Connection | Role | Base URL |
|------------|------|----------|
| `REST_ERP` | Invoke | `https://<erp-host>/erp` |
| `REST_CRM` | Invoke | `https://<crm-host>/crm` |
| `REST_OIC_INBOUND` | Trigger (for order webhook) | OIC-generated invoke URL |
| `FUSION_ERP_REST` | Invoke | `https://<pod>-fa.<region>.oraclecloud.com/fscmRestApi/resources/11.13.18.05` |
| `FUSION_CRM_REST` | Invoke | `https://<pod>-crm.<region>.oraclecloud.com/crmRestApi/resources/11.13.18.05` |
| `FUSION_ERP_ADAPTER` | Invoke (adapter) | Fusion hostname — see [fusion-connection-setup.md](fusion-connection-setup.md) |
| `FUSION_BUSINESS_EVENTS` | Trigger | Fusion Sales Order Created event |

For local testing with tunnel (e.g. ngrok):

```text
https://<subdomain>.ngrok.io/erp
```

Upload OpenAPI from `openapi/erp-orders-api.yaml` and `openapi/crm-customers-api.yaml` when defining connections.

## 2. Integration: Order to CRM Sync

**Type:** App Driven Orchestration  
**Pattern:** Publish to OIC (REST trigger)  
**Spec:** `integrations/order-to-crm-sync/integration-spec.json`

### Flow

1. **REST Trigger** — `POST /orders` (see `openapi/oic-order-webhook.yaml`)
2. **Map** — Use `mappings/order-to-customer.xslt` or OIC visual mapper:
   - `payload.customerEmail` → `email`
   - `payload.customerName` → `fullName`
   - `payload.orderId` → `externalReference`
3. **Invoke** — `REST_CRM` → `POST /customers`
4. **Map response** — CRM customer → OIC response body
5. **Reply** — `201` with `customerId` and `correlationId`

### Activate

Copy the **Integration REST URL** and set on ERP:

```bash
export OIC_WEBHOOK_URL="<integration-invoke-url>"
```

## 3. Integration: Scheduled Customer Reconcile

**Type:** Scheduled Orchestration  
**Schedule:** `0 */15 * * * *` (every 15 minutes)  
**Spec:** `integrations/scheduled-customer-reconcile/integration-spec.json`

### Flow

1. **Invoke** `GET /erp/orders?status=NEW`
2. **For each** order (parallel scope optional)
3. **Map** + **Invoke** `POST /crm/customers`
4. **Invoke** `PATCH /erp/orders/{id}` status `SYNCED` (extend mock ERP if needed)

## 4. Integration: REST Customer Lookup (API-first)

**Type:** API-First / App Driven with REST trigger as API  
**Spec:** `integrations/rest-customer-lookup/integration-spec.json`

### Flow

1. **REST Trigger** — `GET /customers?email={email}`
2. **Invoke** — `GET /crm/customers/by-email`
3. **Reply** — return CRM JSON or `404`

Publish to **OIC API Gateway** for external consumers.

## 5. Import / export

- Export completed integrations as `.iar` from OIC console.
- Place exports under `integrations/exports/` (gitignored) for CI promotion.
- Use OIC CLI for automated deploy:

```bash
oic integration import --file order-to-crm-sync.iar --activate
```

## 6. Verification

```bash
./scripts/simulate-order-event.sh
./scripts/e2e-test.sh
```

Check OIC **Execution** tab for instance status `COMPLETED`.
