# Order to CRM Sync

**Style:** App Driven Orchestration  
**Trigger:** REST `POST /orders` (ERP webhook)

Build this flow in OIC using `integration-spec.json` and `mappings/order-to-customer.xslt`.

After activation, configure ERP:

```bash
export OIC_WEBHOOK_URL="<your-integration-rest-url>"
```
