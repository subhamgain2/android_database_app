# End-to-end OIC employee integration

This project turns the Android SQLite employee demo into a simple Oracle Integration Cloud (OIC) client. The app now supports two integration patterns:

1. **Business events**: add, update, and delete operations publish CloudEvents-style employee events to an OIC REST trigger.
2. **Synchronous API calls**: add, update, and manual sync operations call an OIC employee REST API with the current employee payload.

The Android app remains the system of entry for local employee data. OIC receives events/API requests and can route them to downstream SaaS, ERP, HCM, database, queue, notification, or custom REST adapters.

## Runtime flow

```text
Android SQLite app
  |-- employee.created / employee.updated / employee.deleted event
  |       POST /events
  |
  |-- employee API upsert or manual sync
          POST /employees

Oracle Integration Cloud
  |-- REST trigger: EMPLOYEE_EVENT
  |-- REST trigger: EMPLOYEE_API
  |-- mapper: Android payload -> downstream canonical employee payload
  |-- invoke: target SaaS/REST/database/queue adapter
  |-- response: status, tracking id, and any downstream reference
```

## Android configuration

Configure the OIC endpoints in:

```text
app/src/main/res/values/strings.xml
```

Replace these placeholder values:

```xml
<string name="oic_event_endpoint">https://example.integration.ocp.oraclecloud.com/ic/api/integration/v1/flows/rest/EMPLOYEE_EVENT/1.0/events</string>
<string name="oic_employee_api_endpoint">https://example.integration.ocp.oraclecloud.com/ic/api/integration/v1/flows/rest/EMPLOYEE_API/1.0/employees</string>
<string name="oic_username"></string>
<string name="oic_password"></string>
```

For production, provide credentials through a secure build-time secret mechanism instead of committing them to source control.

## OIC integration 1: employee events

Create an OIC app-driven orchestration with a REST trigger named `EMPLOYEE_EVENT`.

- **Method**: `POST`
- **Path**: `/events`
- **Request content type**: `application/json`
- **Request schema**: `events/employee-event.schema.json`
- **Expected event types**:
  - `employee.created`
  - `employee.updated`
  - `employee.deleted`

Recommended OIC steps:

1. REST trigger receives the event.
2. Validate `type`, `id`, and `data.id`.
3. Switch on `type`.
4. Map `data` to the downstream employee object.
5. Invoke the target adapter.
6. Return a lightweight response:

```json
{
  "status": "accepted",
  "trackingId": "OIC-TRACKING-ID"
}
```

## OIC integration 2: employee API

Create an OIC app-driven orchestration with a REST trigger named `EMPLOYEE_API`.

- **Method**: `POST`
- **Path**: `/employees`
- **Request content type**: `application/json`
- **Contract**: `openapi/employee-integration.yaml`

Recommended OIC steps:

1. REST trigger receives an employee payload.
2. Validate required fields: `id`, `firstName`, `lastName`, `address`, and `salary`.
3. Map Android field names to the target system.
4. Invoke create/update/upsert on the downstream target.
5. Return:

```json
{
  "status": "processed",
  "trackingId": "OIC-TRACKING-ID",
  "employeeId": 101
}
```

## Sample event payload

```json
{
  "specversion": "1.0",
  "id": "f88f7f19-764f-4bf5-8f6a-57f7b892fae5",
  "type": "employee.created",
  "source": "android-database-app",
  "time": "2026-05-31T19:20:00.000Z",
  "datacontenttype": "application/json",
  "data": {
    "id": 101,
    "firstName": "Ada",
    "lastName": "Lovelace",
    "address": "London",
    "salary": 125000.0
  }
}
```

## Sample API payload

```json
{
  "id": 101,
  "firstName": "Ada",
  "lastName": "Lovelace",
  "address": "London",
  "salary": 125000.0
}
```

## Testing from a workstation

After OIC activates the integrations, test them independently before using the Android app:

```bash
curl -u "$OIC_USERNAME:$OIC_PASSWORD" \
  -H "Content-Type: application/json" \
  -d @docs/oic-integration/samples/employee-created-event.json \
  "https://your-oic-host/ic/api/integration/v1/flows/rest/EMPLOYEE_EVENT/1.0/events"
```

```bash
curl -u "$OIC_USERNAME:$OIC_PASSWORD" \
  -H "Content-Type: application/json" \
  -d @docs/oic-integration/samples/employee-api-request.json \
  "https://your-oic-host/ic/api/integration/v1/flows/rest/EMPLOYEE_API/1.0/employees"
```

## Android behavior

- Add employee: saves locally, publishes `employee.created`, then calls the OIC employee API.
- Update employee: updates locally, publishes `employee.updated`, then calls the OIC employee API.
- Delete employee: publishes `employee.deleted` with the deleted employee snapshot.
- Sync OIC menu action: posts all local employees to the OIC employee API.

If endpoints still contain the placeholder host, the app will skip network calls and show a configuration toast.
