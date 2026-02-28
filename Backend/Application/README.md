# application-service

RiskGuard Insurance Platform - Application Service microservice.

## Tech Stack
- Spring Boot 3
- Spring Web
- Spring Data JPA
- MySQL

## Local Run
Update MySQL credentials in `src/main/resources/application.properties` before running.

```powershell
./mvnw spring-boot:run
```

## API Highlights
- POST `/api/applications`
- GET `/api/applications`
- GET `/api/applications/{applicationId}`
- PATCH `/api/applications/{applicationId}/status`
- POST `/api/applications/{applicationId}/documents/upload`

## Notes
- All endpoints are public (no JWT).
- File upload limit is 5MB.
- CORS allows `http://localhost:5173`.

