#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
FSCM="$BASE_URL/fusion/fscmRestApi/resources/11.13.18.05"
CRM="$BASE_URL/fusion/crmRestApi/resources/11.13.18.05"
LOCAL_OIC="${LOCAL_OIC:-$BASE_URL/local-oic}"

echo "==> Fusion + OIC E2E (local mock)"
echo "    FSCM=$FSCM"

echo "==> 1. Create Fusion sales order (Order Hub REST)"
ORDER=$(curl -sf -X POST "$FSCM/salesOrdersForOrderHub" \
  -H "Content-Type: application/json" \
  -d '{
    "BuyingPartyName": "Acme Fusion Ltd",
    "BuyingPartyEmail": "buyer@acmefusion.com",
    "TransactionalCurrencyCode": "USD",
    "RequestedFulfillmentOrganizationName": "Dallas DC",
    "CustomerPONumber": "PO-9001",
    "OrderedAmount": 22000
  }')
echo "$ORDER" | python3 -m json.tool

HEADER_ID=$(echo "$ORDER" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('HeaderId', d.get('headerId')))")

echo "==> 2. Upsert Fusion CRM account (FUSION_CRM_REST)"
ACCOUNT=$(curl -sf -X POST "$CRM/accounts" \
  -H "Content-Type: application/json" \
  -d "{
    \"OrganizationName\": \"Acme Fusion Ltd\",
    \"EmailAddress\": \"buyer@acmefusion.com\",
    \"SourceSystemReference\": \"SO-FUSION\",
    \"CustomerClassCode\": \"ENTERPRISE\"
  }")
echo "$ACCOUNT" | python3 -m json.tool

echo "==> 3. Mark order OIC_SYNCED in Fusion ERP"
curl -sf -X PATCH "$FSCM/salesOrdersForOrderHub/$HEADER_ID" \
  -H "Content-Type: application/json" \
  -d '{"StatusCode":"OIC_SYNCED"}' | python3 -m json.tool

echo "==> 4. Run local OIC fusion-order-to-crm bridge"
curl -sf -X POST "$LOCAL_OIC/fusion-order-to-crm/run" | python3 -m json.tool

echo "==> Fusion E2E completed"
