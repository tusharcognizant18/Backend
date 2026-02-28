# Auth microservice (JWT)

Spring Boot authentication microservice with:

- User registration + login
- BCrypt password hashing
- JWT access token issuance and validation
- Stateless Spring Security filter chain

## Endpoints

- `POST /api/auth/register`
  - body: `{ "username": "alice", "email": "alice@example.com", "password": "Password123!" }`
  - response: **204 No Content**

- `POST /api/auth/login`
  - body: `{ "username": "alice", "password": "Password123!" }`
  - response: `{ "accessToken": "...", "tokenType": "Bearer" }`

- `GET /api/auth/me`
  - header: `Authorization: Bearer <token>`
  - response: `{ "username": "alice", "roles": ["USER"] }`

- `GET /api/auth/health`

## Configuration

In `src/main/resources/application.properties`:

- `auth.jwt.secret` (min 32 chars)
- `auth.jwt.access-token-ttl` (ISO-8601 duration, e.g. `PT15M`)

## Run (Windows PowerShell)

```powershell
cd "C:\Users\2463709\Downloads\auth (1)\auth"
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

## Notes for production

- Put `AUTH_JWT_SECRET` in a secret manager / environment variable.
- Use HTTPS behind your gateway.
- Consider adding refresh tokens + rotation, account lockout, email verification, and audit logs.

