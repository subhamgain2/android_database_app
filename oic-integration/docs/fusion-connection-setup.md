# Oracle Fusion Cloud — OIC Connection Setup

Configure OIC to connect to **Oracle Fusion Cloud ERP** (orders) and **Fusion CX / CRM** (accounts), using REST and/or the native **Oracle Fusion Applications** adapter.

## Prerequisites

| Item | Details |
|------|---------|
| Fusion URL | `https://{pod}-fa.{region}.oraclecloud.com` (ERP) |
| CRM URL | `https://{pod}-crm.{region}.oraclecloud.com` (CX) |
| Integration user | Fusion user with Order Management + CRM roles |
| IDCS / OAuth app | Confidential app with client credentials for REST |
| OIC | Gen3 integration instance in same region (recommended) |

## Connection options

| Template | OIC adapter | Use case |
|----------|-------------|----------|
| `fusion-erp-rest-connection.json` | REST | Order Hub REST, custom FSCM resources |
| `fusion-crm-rest-connection.json` | REST | CRM accounts, contacts |
| `fusion-applications-adapter-connection.json` | Oracle Fusion Applications | Prebuilt ERP operations (SOAP catalog) |
| `fusion-business-events-connection.json` | Fusion Applications (trigger) | Real-time order created events |

## 1. REST connection to Fusion ERP (recommended for Order Hub)

1. In OIC: **Integrations → Connections → Create → REST**.
2. Name: `FUSION_ERP_REST`.
3. Upload `openapi/fusion-fscm-sales-orders.yaml`.
4. **Connection URL** (example):

   ```text
   https://exgs-dev1-fa.us2.oraclecloud.com/fscmRestApi/resources/11.13.18.05
   ```

5. **Security policy**: OAuth 2.0 (Client Credentials or Authorization Code).
6. **Token URL** (IDCS):

   ```text
   https://idcs-xxxxxxxx.identity.oraclecloud.com/oauth2/v1/token
   ```

7. **Scope**: Use scope from your IDCS app (often includes Fusion resource consumer scope).
8. **Test** with `GET /salesOrdersForOrderHub?limit=1`.

### Local mock (no Fusion tenant)

```text
http://localhost:8080/fusion/fscmRestApi/resources/11.13.18.05
```

Security: **No security policy**.

## 2. REST connection to Fusion CRM

1. Create REST connection `FUSION_CRM_REST`.
2. Upload `openapi/fusion-crm-accounts.yaml`.
3. URL:

   ```text
   https://exgs-dev1-crm.us2.oraclecloud.com/crmRestApi/resources/11.13.18.05
   ```

4. Same OAuth app as ERP (ensure CRM scopes / roles on integration user).

## 3. Oracle Fusion Applications adapter

1. **Connections → Create → Oracle Fusion Applications**.
2. Name: `FUSION_ERP_ADAPTER`.
3. Host: `exgs-dev1-fa.us2.oraclecloud.com` (no `https://`).
4. Credentials: Fusion integration user password or OAuth.
5. **Test** — OIC downloads service catalog (ERP Cloud → Order Management).
6. Use in **Invoke** activities: e.g. *Get Sales Order*, *Update Sales Order*.

See `connections/fusion-applications-adapter-connection.json`.

## 4. Fusion business events (trigger)

1. Reuse `FUSION_ERP_ADAPTER` or create `FUSION_BUSINESS_EVENTS`.
2. New integration → Trigger: **Oracle Fusion Applications**.
3. Event: **Order Management → Sales Order Created** (name may vary by release).
4. Activate — Fusion registers subscription to OIC endpoint.
5. Build flow per `integrations/fusion-event-order-to-crm/integration-spec.json`.

Sample payload: `samples/fusion-sales-order-created-event.json`.

## 5. OAuth checklist (IDCS)

1. Register confidential OAuth client in IDCS (or Fusion Security Console).
2. Assign **ERP Integration Specialist** / **CRM Sales Administrator** (as needed) to integration user.
3. In OIC connection, reference:
   - Client ID → OIC connection or lookup `FUSION_OAUTH_CLIENT_ID`
   - Client Secret → lookup `FUSION_OAUTH_CLIENT_SECRET`
4. Enable **Client Credentials** grant for scheduled integrations.

## 6. Build integrations

| Integration | Spec file |
|-------------|-----------|
| Scheduled Fusion order → CRM account | `integrations/fusion-order-to-crm-sync/integration-spec.json` |
| Event-driven order → CRM | `integrations/fusion-event-order-to-crm/integration-spec.json` |

Mapping: `mappings/fusion-order-to-account.xslt`.

## 7. Verify locally

```bash
cd oic-integration/mock-services && ./gradlew bootRun
cd oic-integration && ./scripts/fusion-e2e-test.sh
```

## 8. Verify in Fusion + OIC

1. Create/book a sales order in Fusion OM.
2. Open OIC **Monitor → Integrations → Instances**.
3. Confirm `COMPLETED` and account created in Fusion CRM (or mock CRM if hybrid).

## Troubleshooting

| Issue | Fix |
|-------|-----|
| HTTP 401 on REST | Refresh OAuth client; check scope and clock skew |
| Empty `items[]` | Adjust `q` filter; confirm orders exist in Order Hub |
| Adapter test fails | Verify hostname, user locked, VPN/allowlist for OIC egress |
| Event not firing | Re-activate integration; check Fusion **ESS** / event subscription status |
