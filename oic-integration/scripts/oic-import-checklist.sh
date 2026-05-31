#!/usr/bin/env bash
# Pre-flight checklist before building integrations in OIC Designer

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

echo "OIC Import Checklist"
echo "===================="
echo "[ ] Tenant: Oracle Integration Cloud Gen3"
echo "[ ] Connections:"
echo "    - REST_ERP  -> $(jq -r '.properties.connectionURL' "$ROOT/connections/rest-erp-connection.json")"
echo "    - REST_CRM  -> $(jq -r '.properties.connectionURL' "$ROOT/connections/rest-crm-connection.json")"
echo "    - FUSION_ERP_REST / FUSION_CRM_REST / FUSION_ERP_ADAPTER (see docs/fusion-connection-setup.md)"
echo "[ ] Upload OpenAPI:"
echo "    - $ROOT/openapi/erp-orders-api.yaml"
echo "    - $ROOT/openapi/crm-customers-api.yaml"
echo "[ ] Integrations (see integration-spec.json in each folder):"
for dir in "$ROOT/integrations"/*/; do
  name=$(basename "$dir")
  echo "    - $name"
done
echo "[ ] Activate order-to-crm-sync and set OIC_WEBHOOK_URL on ERP"
echo "[ ] Run: ./scripts/e2e-test.sh (local) or ./scripts/simulate-order-event.sh (cloud)"
