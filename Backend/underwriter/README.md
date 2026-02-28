# Underwriter Service - RiskGuard Insurance Platform

A production-ready Spring Boot microservice for managing underwriter operations, decisions, and application reviews in the RiskGuard Insurance Platform.

## Service Information

- **Name:** underwriter-service
- **Port:** 8008
- **Database:** MySQL (riskguard_underwriter)
- **Authentication:** JWT Token-based (Stateless)
- **Java Version:** 21
- **Spring Boot Version:** 3.5.10

## Features

### 1. Underwriting Decision Management
- Create and record underwriting decisions on applications
- Track decision history with timestamps
- Support for APPROVED, DECLINED, and REVIEW_REQUIRED statuses
- Calculate and apply premium adjustments
- Internal notes and reasoning documentation

### 2. Underwriter Profile Management
- Manage underwriter information (firstName, lastName, email, etc.)
- Track specialization and years of experience
- Monitor underwriter status (ACTIVE, INACTIVE, ON_LEAVE)
- Retrieve underwriter profile information

### 3. Preferences & Settings
- Email notification preferences
- Daily report email settings
- Auto-approve risk score thresholds
- Risk assessment level configuration (BASIC, STANDARD, COMPREHENSIVE)

### 4. Underwriting Rules
- Create and manage underwriting rules by product type
- Define risk score ranges and default decisions
- Configure premium factors for risk categories
- Update (but not create/delete) via API

### 5. Dashboard & Analytics
- Total applications reviewed
- Pending applications count
- Approved/Declined application counts
- Average processing time calculation

## API Endpoints

### Underwriter Profile
```
GET    /api/underwriters/{id}           - Get underwriter info
GET    /api/underwriters                - List all underwriters
PUT    /api/underwriters/{id}           - Update profile (admin)
```

### Preferences
```
GET    /api/underwriter-preferences     - Get all preferences (admin)
GET    /api/underwriter-preferences/{id} - Get my preferences
POST   /api/underwriter-preferences     - Create preferences
PUT    /api/underwriter-preferences/{id} - Update my preferences
```

### Rules
```
GET    /api/underwriter-rules           - Get my rules
GET    /api/underwriter-rules/{id}      - Get specific rule
PUT    /api/underwriter-rules/{id}      - Update rule (UPDATE ONLY)
```

### Application Review
```
GET    /api/underwriter/applications    - List applications to review
GET    /api/underwriter/applications/{id} - Get application details
POST   /api/underwriter/applications/{id}/approve - Approve application
POST   /api/underwriter/applications/{id}/reject  - Reject application
GET    /api/underwriter/dashboard       - Get dashboard statistics
```

### Decisions (Legacy)
```
GET    /api/underwriter/decisions       - Get all decisions
POST   /api/underwriter/decisions       - Create decision
GET    /api/underwriter/decisions/history - Get my decision history
GET    /api/underwriter/decisions/application/{appId} - Get decisions by app
```

## Security Configuration

### JWT Authentication
- Extracts JWT token from `Authorization: Bearer <token>` header
- Validates token signature and expiration
- Extracts `userId` and `role` claims
- Sets request attributes and SecurityContext
- Requires UNDERWRITER role for authenticated endpoints

### CORS Configuration
- Allowed Origin: `http://localhost:5173` (Frontend)
- Allowed Methods: GET, POST, PUT, DELETE, OPTIONS
- Credentials: Enabled
- Max Age: 3600 seconds

### Session Management
- Stateless session policy (STATELESS)
- No server-side session storage
- Each request includes full authentication information

## Database Schema

### Tables

1. **underwriters**
   - Stores underwriter profile information
   - Unique email constraint
   - Indexes on: user_id, email, specialization, status

2. **underwriting_decisions**
   - Records each decision made on applications
   - Foreign key to underwriters
   - Indexes on: application_id, customer_id, underwriter_id, decision, decision_date

3. **underwriter_preferences**
   - User-specific settings and preferences
   - One-to-one relationship with underwriters
   - Unique constraint on underwriter_id

4. **underwriter_rules**
   - Pre-defined underwriting rules
   - Indexed by underwriter_id and product_type
   - Supports complex query patterns for rule matching

## Configuration

### application.properties

```properties
# Server
server.port=8008

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/riskguard_underwriter
spring.datasource.username=root
spring.datasource.password=root

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# JWT
jwt.secret=your-super-secret-key-min-32-characters-for-production-security-12345
jwt.expiration=86400000

# Logging
logging.level.com.cts.riskguard=DEBUG
```

## Data Models

### DecisionEnum
- APPROVED
- DECLINED
- REVIEW_REQUIRED

### RiskAssessmentLevelEnum
- BASIC
- STANDARD
- COMPREHENSIVE

### UnderwriterStatusEnum
- ACTIVE
- INACTIVE
- ON_LEAVE

## Building & Running

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Run with Maven Wrapper (Windows)
```bash
mvnw.cmd spring-boot:run
```

## Dependencies

- Spring Boot 3.5.10
- Spring Data JPA
- Spring Security
- Spring Web
- MySQL Connector Java 8.0
- JJWT 0.12.3 (JWT Processing)
- Lombok (Code Generation)
- Jackson (JSON Processing)

## Error Handling

The service includes centralized error handling for:
- IllegalArgumentException (400 Bad Request)
- General Exceptions (500 Internal Server Error)

Error responses include descriptive messages for debugging.

## Logging

- Root Level: INFO
- Application Level: DEBUG
- Security Level: DEBUG
- Hibernate SQL: DEBUG

## Sample Request/Response

### Create Decision
**Request:**
```json
POST /api/underwriter/decisions
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "applicationId": 123,
  "customerId": 456,
  "riskScore": 45,
  "decision": "APPROVED",
  "reason": "Application meets criteria",
  "premiumAdjustment": 1.1,
  "notes": "Standard underwriting process"
}
```

**Response:**
```json
{
  "id": 1,
  "applicationId": 123,
  "customerId": 456,
  "underwriterId": 789,
  "riskScore": 45,
  "decision": "APPROVED",
  "reason": "Application meets criteria",
  "premiumAdjustment": 1.1,
  "decisionDate": "2026-02-16T10:30:00",
  "notes": "Standard underwriting process",
  "createdAt": "2026-02-16T10:30:00"
}
```

## Production Considerations

1. **JWT Secret Key:** Change `jwt.secret` to a secure, randomly generated key (minimum 32 characters)
2. **Database Credentials:** Update username/password for production database
3. **Logging Levels:** Adjust logging levels appropriately for production
4. **CORS Configuration:** Update allowed origins for production frontend URLs
5. **SSL/TLS:** Enable HTTPS in production
6. **Database Backups:** Implement regular backup strategies
7. **Monitoring:** Set up application monitoring and alerting

## Integration Points

The service integrates with:
- **Auth Service:** Validates JWT tokens
- **Application Service:** Retrieves application details for review
- **Notification Service:** Sends email notifications based on preferences
- **Customer Service:** Links customer information to decisions

## Future Enhancements

- Batch decision processing
- Rule engine optimization
- Advanced analytics and reporting
- Email notification integration
- Audit trail logging
- Performance metrics tracking

