# Payment Microservice (Spring Boot)

## What this provides
- Premium Payment CRUD + Pay (PUT) endpoint under `/premiumPayments`
- Toggleable Spring Security + JWT filter via `app.security.enabled` (default `false`)
- Always-on database encryption for sensitive fields using a JPA `AttributeConverter`
- DTO-only API responses (entities never exposed)

## Configure
Update `src/main/resources/application.properties`:
- `spring.datasource.*` for your MySQL
- `app.crypto.aes.secret` (required at runtime; used to encrypt card/account/upi)
- `app.security.enabled` and `app.security.jwt.secret` (when you turn on API security)

## Run
```powershell
cd C:\Users\2463709\Downloads\payment\payment
.\mvnw test
.\mvnw spring-boot:run
```

## Notes
- CVV is accepted in request DTOs for validation but is **never persisted**.
- Responses always return **masked** sensitive values (e.g., card `XXXX-XXXX-XXXX-1234`).

