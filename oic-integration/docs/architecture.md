# Architecture

## Business scenario

When a **sales order** is created in ERP, OIC must:

1. Receive the order event (REST trigger or scheduled poll).
2. Transform the order payload into a CRM **customer upsert**.
3. Call the CRM REST API and return correlation metadata.

A separate **customer lookup** REST API is exposed via OIC for portals and mobile apps.

## Components

### Mock ERP (`/erp`)

- `POST /erp/orders` — create order; optionally fires webhook to `OIC_WEBHOOK_URL`.
- `GET /erp/orders` — list orders (used by scheduled reconcile).
- `GET /erp/orders/{id}` — get single order.

### Mock CRM (`/crm`)

- `POST /crm/customers` — create or update customer (idempotent on `email`).
- `GET /crm/customers` — list customers.
- `GET /crm/customers/by-email?email=` — lookup for OIC REST API integration.

### Event publisher

On order creation, if `OIC_WEBHOOK_URL` is set, ERP posts:

```json
{
  "eventType": "ORDER_CREATED",
  "eventId": "uuid",
  "timestamp": "2026-05-31T12:00:00Z",
  "payload": { /* Order object */ }
}
```

This matches the OIC REST trigger request body defined in `openapi/oic-order-webhook.yaml`.

## Security (production)

- Use OAuth 2.0 client credentials or JWT for OIC REST connections.
- Store secrets in OIC **lookup** or Oracle Vault — not in source control.
- Restrict mock services to private subnets; OIC uses **Connectivity Agent** or public HTTPS with mTLS as required.

## Error handling

Integrations should use OIC **global fault handlers**:

- `400` from CRM → business fault, no retry.
- `5xx` or timeout → retry with exponential backoff (default OIC policy).
- Dead-letter → store in ATP table or raise alert (customize per tenant).
