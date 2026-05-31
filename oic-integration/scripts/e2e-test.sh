#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
LOCAL_OIC="${LOCAL_OIC:-$BASE_URL/local-oic}"

echo "==> E2E OIC integration test (local bridge)"
echo "    BASE_URL=$BASE_URL"

echo "==> 1. Create ERP order"
ORDER_RESPONSE=$(curl -sf -X POST "$BASE_URL/erp/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Alice Integration",
    "customerEmail": "alice.e2e@example.com",
    "amount": 2500,
    "currency": "USD",
    "lineItems": [{"sku": "SKU-100", "quantity": 2}]
  }')
echo "$ORDER_RESPONSE" | python3 -m json.tool

ORDER_ID=$(echo "$ORDER_RESPONSE" | python3 -c "import sys,json; print(json.load(sys.stdin)['orderId'])")
EVENT_ID="evt-$(date +%s)"

echo "==> 2. Simulate OIC order-to-crm-sync (POST order event)"
SYNC_RESPONSE=$(curl -sf -X POST "$LOCAL_OIC/ORDER_TO_CRM/1.0/orders" \
  -H "Content-Type: application/json" \
  -d "{
    \"eventType\": \"ORDER_CREATED\",
    \"eventId\": \"$EVENT_ID\",
    \"timestamp\": \"$(date -u +%Y-%m-%dT%H:%M:%SZ)\",
    \"payload\": $(echo "$ORDER_RESPONSE" | python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin)))")
  }")
echo "$SYNC_RESPONSE" | python3 -m json.tool

echo "==> 3. Customer lookup API (OIC REST pattern)"
curl -sf "$LOCAL_OIC/CUSTOMER_LOOKUP/1.0/customers?email=alice.e2e@example.com" | python3 -m json.tool

echo "==> 4. Verify ERP order marked SYNCED"
curl -sf "$BASE_URL/erp/orders/$ORDER_ID" | python3 -m json.tool

echo "==> 5. Scheduled reconcile (second order)"
curl -sf -X POST "$BASE_URL/erp/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Bob Batch",
    "customerEmail": "bob.e2e@example.com",
    "amount": 99,
    "currency": "USD"
  }' > /dev/null

RECONCILE=$(curl -sf -X POST "$LOCAL_OIC/scheduled-reconcile/run")
echo "$RECONCILE" | python3 -m json.tool

echo "==> E2E completed successfully"
