# Risk Assessment Service (risk-service)

A complete Spring Boot microservice for risk assessment and evaluation in the RiskGuard Insurance Platform.

## Overview

The Risk Assessment Service provides:
- **Comprehensive Risk Calculation** for Health, Motor, and Life Insurance
- **Risk Rule Management** with dynamic thresholds
- **Assessment Tracking** with detailed component analysis
- **MySQL Database** persistence
- **RESTful APIs** for integration
- **CORS Support** for frontend integration at `http://localhost:5173`

## Features

### 1. Risk Assessment
- Calculate risk scores based on insurance type
- Support for HEALTH, MOTOR, LIFE, and GENERAL insurance types
- Detailed risk component breakdown with weighted calculations
- Automatic rule-based decisions (APPROVED, DECLINED, REVIEW_REQUIRED)

### 2. Health Insurance Risk Calculation
- **Age Risk** (18% weight): 18-75+ age brackets
- **BMI Risk** (22% weight): Underweight, Healthy, Overweight, Obese levels
- **Pre-existing Conditions** (25% weight): Medical condition analysis
- **Lifestyle Risk** (18% weight): Tobacco use assessment
- **Medical History** (17% weight): Surgery, hospitalization, chronic conditions
- **Comorbidity Multiplier**: Compound risk factor for multiple conditions

### 3. Motor Insurance Risk Calculation
- **Driver Age Risk** (25% weight)
- **Driving Experience** (20% weight)
- **License Type** (10% weight)
- **Vehicle Age** (12% weight)
- **Engine CC** (8% weight)
- **Claim Frequency** (15% weight)
- **Location Risk** (10% weight)
- **Driving History Penalties**
- **Motor Multiplier**: Combined high-risk factor multiplier

### 4. Life Insurance Risk Calculation
- **Age Risk** (25% weight)
- **Occupation Risk** (20% weight)
- **Health Status** (35% weight)
- **Lifestyle Risk** (20% weight)

### 5. Risk Rules Management
- Pre-configured risk decision thresholds
- Rule updates (no create/delete - rules are system-defined)
- Support for all insurance product types with `productType` field
- Premium calculation factors and approval thresholds

## Technology Stack

- **Java 21**
- **Spring Boot 3.5.10**
- **Spring Data JPA**
- **MySQL 8.0+**
- **Lombok**
- **Jackson (JSON Processing)**
- **Spring Security**
- **Spring Web MVC**

## Database Schema

### risk_assessments Table
```sql
CREATE TABLE risk_assessments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    risk_score INT NOT NULL,
    risk_level VARCHAR(50),
    risk_components JSON,
    assessment_type VARCHAR(50),
    coverage_limits JSON,
    rules_applied JSON,
    exclusions JSON,
    result VARCHAR(50),
    reason TEXT,
    assessment_date DATETIME,
    assessed_by VARCHAR(100),
    status VARCHAR(50),
    created_at DATETIME NOT NULL,
    UNIQUE INDEX idx_app_customer (application_id, customer_id)
);
```

### risk_rules Table
```sql
CREATE TABLE risk_rules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_type VARCHAR(50) NOT NULL,
    label VARCHAR(255),
    score_min INT NOT NULL,
    score_max INT NOT NULL,
    decision VARCHAR(50) NOT NULL,
    premium VARCHAR(50),
    rules JSON,
    age_limit INT,
    max_risk_score INT,
    auto_approve_threshold INT,
    created_at DATETIME NOT NULL,
    UNIQUE INDEX idx_product_score (product_type, score_min, score_max)
);
```

## API Endpoints

### Risk Assessment Endpoints

**Create Assessment**
```
POST /api/risk/assessments
Content-Type: application/json

{
    "applicationId": 1,
    "customerId": 1768213414882,
    "assessmentType": "HEALTH",
    "applicationData": {
        "age": 35,
        "bmi": 25.5,
        "preExistingConditions": "diabetes",
        "tobaccoUse": false,
        "medicalHistory": "clean"
    }
}
```

**Get All Assessments**
```
GET /api/risk/assessments
```

**Get Assessment by ID**
```
GET /api/risk/assessments/{id}
```

**Get Assessment by Application ID**
```
GET /api/risk/assessments/application/{applicationId}
```

**Get Assessments by Customer ID**
```
GET /api/risk/assessments/customer/{customerId}
```

**Update Assessment**
```
PUT /api/risk/assessments/{id}
Content-Type: application/json

{
    "status": "ESCALATED",
    "reason": "Escalated for manual review",
    "escalatedTo": "UNDERWRITER_123"
}
```

### Risk Rule Endpoints

**Get All Rules**
```
GET /api/risk/rules
```

**Get Rule by ID**
```
GET /api/risk/rules/{id}
```

**Get Rules by Product Type**
```
GET /api/risk/rules/by-type/{productType}
```

**Update Rule**
```
PUT /api/risk/rules/{id}
Content-Type: application/json

{
    "scoreMin": 0,
    "scoreMax": 35,
    "decision": "APPROVED",
    "premium": "0.9",
    "label": "Health Insurance - Low Risk",
    "rules": ["Age between 18-65", "No critical conditions"]
}
```

**Evaluate Risk**
```
POST /api/risk/rules/evaluate
Content-Type: application/json

{
    "riskScore": 28,
    "insuranceType": "health"
}
```

## Configuration

### application.properties
```properties
spring.application.name=risk-service
server.port=8009

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/riskguard_risk?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Logging
logging.level.root=INFO
logging.level.com.cts.riskguard=DEBUG

# Jackson
spring.jackson.default-property-inclusion=non_null
spring.jackson.serialization.write-dates-as-timestamps=false
```

## Building and Running

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Or using JAR:
```bash
mvn clean package
java -jar target/riskengine-0.0.1-SNAPSHOT.jar
```

### Service URL
- **Base URL**: `http://localhost:8009`
- **Health Check**: `http://localhost:8009/api/risk/rules` (GET)

## Database Setup

### Create Database
```sql
CREATE DATABASE riskguard_risk;
USE riskguard_risk;
```

### Tables Created Automatically
- `risk_assessments` - JPA will auto-create
- `risk_rules` - JPA will auto-create

### Initial Data
Run the `data.sql` file for initial risk rules:
```sql
-- Automatic initialization on application startup
```

## Risk Score Interpretation

| Score Range | Risk Level | Decision |
|-------------|-----------|----------|
| 0-25       | LOW       | APPROVED |
| 26-50      | MODERATE  | APPROVED |
| 51-75      | ELEVATED  | REVIEW_REQUIRED |
| 76-100     | HIGH      | DECLINED |

## Health Risk Calculation Example

For a 35-year-old with:
- BMI: 25.5 (Overweight)
- Pre-existing: Diabetes
- Tobacco: No
- Medical History: Clean

```
Age Risk: 15 × 0.18 = 2.7
BMI Risk: 20 × 0.22 = 4.4
Conditions: 25 × 0.25 = 6.25
Lifestyle: 0 × 0.18 = 0
History: 0 × 0.17 = 0
Base Score: 13.6
Multiplier: 1.1 (1 condition)
Final Score: 15 (LOW)
```

## Motor Risk Calculation Example

For a 28-year-old driver with:
- Experience: 5 years
- License: Standard
- Vehicle Age: 3 years
- Engine CC: 1200
- Claims: 0
- Location: Zone B

```
Driver Age: 30 × 0.25 = 7.5
Experience: 25 × 0.20 = 5.0
License: 15 × 0.10 = 1.5
Vehicle Age: 12 × 0.12 = 1.44
Engine: 15 × 0.08 = 1.2
Claims: 10 × 0.15 = 1.5
Location: 10 × 0.10 = 1.0
History: 0
Base Score: 17.64
Multiplier: 1.0
Final Score: 18 (LOW)
```

## Frontend Integration

The service is configured for CORS with frontend at `http://localhost:5173`.

### Response Format Example
```json
{
  "id": 1,
  "applicationId": 1,
  "customerId": 1768213414882,
  "riskScore": 26,
  "riskLevel": "LOW",
  "riskComponents": {
    "ageRisk": 15,
    "bmiRisk": 20,
    "bmiStatus": "overweight",
    "preExistingConditionsRisk": 40,
    "conditionCount": 1,
    "lifestyleRisk": 35,
    "tobaccoUse": false,
    "medicalHistoryRisk": 11,
    "comorbidityMultiplier": 1
  },
  "assessmentType": "HEALTH",
  "result": "APPROVED",
  "reason": "Low risk profile. Approved with standard coverage.",
  "assessmentDate": "2026-02-18T10:30:45.123Z",
  "assessedBy": "AUTOMATED_SYSTEM",
  "status": "COMPLETED",
  "rulesApplied": ["LOW_RISK"],
  "exclusions": [],
  "coverageLimits": {
    "coverage": "STANDARD",
    "premiumFactor": 0.8
  },
  "createdAt": "2026-02-18T10:30:45.123Z"
}
```

## Project Structure

```
com.cts.riskguard.riskengine/
├── controller/
│   ├── RiskAssessmentController.java
│   └── RiskRuleController.java
├── service/
│   ├── RiskAssessmentService.java
│   ├── RiskRuleService.java
│   └── RiskCalculationResult.java
├── entity/
│   ├── RiskAssessment.java
│   ├── RiskRule.java
│   └── enum/
│       ├── RiskLevel.java
│       ├── RiskAssessmentResult.java
│       ├── AssessmentStatus.java
│       └── InsuranceType.java
├── repository/
│   ├── RiskAssessmentRepository.java
│   └── RiskRuleRepository.java
├── dto/
│   ├── request/
│   │   ├── CreateRiskAssessmentRequest.java
│   │   ├── RiskEvaluationRequest.java
│   │   ├── UpdateRiskRuleRequest.java
│   │   └── UpdateRiskAssessmentRequest.java
│   └── response/
│       ├── RiskAssessmentResponse.java
│       ├── RiskRuleResponse.java
│       ├── RiskDecisionResponse.java
│       └── RiskAnalyticsResponse.java
├── config/
│   ├── JacksonConfig.java
│   └── CorsConfig.java
├── exception/
│   └── GlobalExceptionHandler.java
└── RiskengineApplication.java
```

## Testing

### Test Health Endpoint
```bash
curl -X GET http://localhost:8009/api/risk/rules
```

### Test Create Assessment
```bash
curl -X POST http://localhost:8009/api/risk/assessments \
  -H "Content-Type: application/json" \
  -d '{
    "applicationId": 1,
    "customerId": 1768213414882,
    "assessmentType": "HEALTH",
    "applicationData": {
      "age": 35,
      "bmi": 25.5,
      "preExistingConditions": "diabetes",
      "tobaccoUse": false
    }
  }'
```

## Notes

- Risk calculations are deterministic and reproducible
- All dates are in ISO 8601 format with UTC timezone
- JSON fields are stored as MySQL JSON columns for efficient querying
- Service uses connection pooling for optimal database performance
- Transactions are managed at the service layer

## License

Proprietary - RiskGuard Insurance Platform

