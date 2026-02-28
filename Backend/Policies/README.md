# RiskGuard Policy Service (policy-service)

Standalone Spring Boot microservice for managing insurance policies.

- **Service name**: `policy-service`
- **Port**: `8004`
- **DB**: MySQL (prod) / H2 (dev profile)
- **Auth**: None (public endpoints, stateless)

## API

Base path: `/api/policies`

### Create Policy
`POST /api/policies`

Accepts db.json-aligned fields. `id` is generated in the format `POL-{customerId}-{timestamp}`.

### Get All Policies
`GET /api/policies`

### Get Policy By Id
`GET /api/policies/{policyId}`

### Get Policies By Customer
`GET /api/policies/customer/{customerId}`

Returns **all** policies for the customer across statuses `active`, `expired`, `lapsed`.

### Get Policies By Status
`GET /api/policies/status/{status}`

Allowed statuses: `active`, `expired`, `lapsed`.

### Update Policy Status
`PATCH /api/policies/{policyId}/status`

Body:

```json
{ "status": "expired" }
```

Allowed transitions:
- `active -> expired`
- `active -> lapsed`

### Renew Policy
`PATCH /api/policies/{policyId}/renew`

Body:

```json
{ "newEndDate": "2028-01-08", "newRenewalDate": "2029-01-08" }
```

## Running locally

### Option A: Run with MySQL (production-like)

Update `src/main/resources/application.properties` with the right MySQL credentials.

Common errors:

#### 1) `Access denied for user 'root'@'localhost'`

It means either the password is wrong or the `root` user isn't allowed to authenticate that way.

Recommendation: create a dedicated user for the app.

#### 2) `Unknown database 'policy_service_db'`

This means the schema doesn't exist yet.

This project uses `createDatabaseIfNotExist=true` in the JDBC URL, so the DB will be created automatically **if** the MySQL user has permission to create databases.

If your MySQL user doesn't have permission, run the provided script:

- `mysql-init.sql`

Then run the service:

```powershell
./mvnw.cmd spring-boot:run
```

### Option B: Run without MySQL (dev profile, in-memory H2)

```powershell
./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

(Dev profile config is in `src/main/resources/application-dev.properties`.)

## Notes

- `exclusions` is stored as JSON (string payload in the API).
- Final premium is computed as `basePremium × riskFactor × coverageMultiplier` when those values are provided.
