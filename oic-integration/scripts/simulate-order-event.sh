#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
OIC_WEBHOOK_URL="${OIC_WEBHOOK_URL:-}"

if [[ -z "$OIC_WEBHOOK_URL" ]]; then
  echo "Set OIC_WEBHOOK_URL to your activated OIC integration REST endpoint."
  echo "Example: export OIC_WEBHOOK_URL=https://tenant.integration.ocp.oraclecloud.com/.../orders"
  exit 1
fi

echo "==> Creating order in ERP (webhook will fire to OIC)"
ORDER_RESPONSE=$(curl -sf -X POST "$BASE_URL/erp/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Cloud OIC User",
    "customerEmail": "cloud.oic@example.com",
    "amount": 500,
    "currency": "USD"
  }')
echo "$ORDER_RESPONSE" | python3 -m json.tool
echo "==> Order created; check OIC execution console for instance status."
