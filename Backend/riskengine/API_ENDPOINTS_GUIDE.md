# Risk Assessment Service - API Endpoints Guide

## Service Information
- **Base URL**: `http://localhost:8009`
- **Application Name**: risk-service
- **Port**: 8009

---

## 1. Health Check
Verify the service is running and database is connected.

```http
GET http://localhost:8009/api/risk/rules
```

**Expected Response**: List of risk rules (should return 200 OK)

---

## 2. Risk Assessment Endpoints

### 2.1 Create a New Risk Assessment
Creates a risk assessment for a customer based on insurance type.

```http
POST http://localhost:8009/api/risk/assessments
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

**Response**: 
```json
{
    "id": 1,
    "applicationId": 1,
    "customerId": 1768213414882,
    "riskScore": 26,
    "riskLevel": "LOW",
    "result": "APPROVED",
    "assessmentType": "HEALTH",
    "status": "COMPLETED",
    "createdAt": "2026-02-18T10:30:45.123Z"
}
```

---

### 2.2 Get All Risk Assessments
Retrieve all risk assessments from the database.

```http
GET http://localhost:8009/api/risk/assessments
```

**Expected Response**: Array of all risk assessments with 200 OK

---

### 2.3 Get Assessment by ID
Retrieve a specific assessment by its ID.

```http
GET http://localhost:8009/api/risk/assessments/{id}
```

**Example**:
```http
GET http://localhost:8009/api/risk/assessments/1
```

---

### 2.4 Get Assessment by Application ID
Retrieve assessments for a specific application.

```http
GET http://localhost:8009/api/risk/assessments/application/{applicationId}
```

**Example**:
```http
GET http://localhost:8009/api/risk/assessments/application/1
```

---

### 2.5 Get Assessments by Customer ID
Retrieve all assessments for a specific customer.

```http
GET http://localhost:8009/api/risk/assessments/customer/{customerId}
```

**Example**:
```http
GET http://localhost:8009/api/risk/assessments/customer/1768213414882
```

---

### 2.6 Update Assessment Status
Update the status and details of an existing assessment.

```http
PUT http://localhost:8009/api/risk/assessments/{id}
Content-Type: application/json

{
    "status": "ESCALATED",
    "reason": "Escalated for manual review",
    "escalatedTo": "UNDERWRITER_123"
}
```

**Example**:
```http
PUT http://localhost:8009/api/risk/assessments/1
Content-Type: application/json

{
    "status": "COMPLETED",
    "reason": "Assessment completed successfully"
}
```

---

## 3. Risk Rule Endpoints

### 3.1 Get All Risk Rules
Retrieve all risk decision rules configured in the system.

```http
GET http://localhost:8009/api/risk/rules
```

**Expected Response**: Array of all risk rules

---

### 3.2 Get Rule by ID
Retrieve a specific risk rule by its ID.

```http
GET http://localhost:8009/api/risk/rules/{id}
```

**Example**:
```http
GET http://localhost:8009/api/risk/rules/1
```

---

### 3.3 Get Rules by Product Type
Retrieve all rules for a specific insurance product type.

```http
GET http://localhost:8009/api/risk/rules/by-type/{productType}
```

**Example** (Product Types: HEALTH, MOTOR, LIFE, GENERAL):
```http
GET http://localhost:8009/api/risk/rules/by-type/HEALTH
GET http://localhost:8009/api/risk/rules/by-type/MOTOR
GET http://localhost:8009/api/risk/rules/by-type/LIFE
```

---

### 3.4 Update Risk Rule
Update risk decision thresholds and premium factors.

```http
PUT http://localhost:8009/api/risk/rules/{id}
Content-Type: application/json

{
    "scoreMin": 0,
    "scoreMax": 35,
    "decision": "APPROVED",
    "premium": "0.9",
    "label": "Health Insurance - Low Risk",
    "rules": ["Age between 18-65", "No critical conditions"],
    "productType": "HEALTH"
}
```

---

### 3.5 Evaluate Risk Score
Evaluate a risk score against configured rules to get a decision.

```http
POST http://localhost:8009/api/risk/rules/evaluate
Content-Type: application/json

{
    "riskScore": 28,
    "insuranceType": "health"
}
```

**Expected Response**:
```json
{
    "riskScore": 28,
    "riskLevel": "MODERATE",
    "decision": "APPROVED",
    "premiumFactor": 1.0,
    "message": "Risk assessment complete"
}
```

---

## Risk Score & Decision Reference

| Score Range | Risk Level | Decision |
|------------|-----------|----------|
| 0-25 | LOW | APPROVED |
| 26-50 | MODERATE | APPROVED |
| 51-75 | ELEVATED | REVIEW_REQUIRED |
| 76-100 | HIGH | DECLINED |

---

## Insurance Types Supported
- `HEALTH` - Health Insurance Assessment
- `MOTOR` - Motor/Auto Insurance Assessment
- `LIFE` - Life Insurance Assessment
- `GENERAL` - General Insurance Assessment

---

## Testing with cURL Examples

### Test Health Endpoint
```bash
curl -X GET http://localhost:8009/api/risk/rules
```

### Create Health Insurance Assessment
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
      "tobaccoUse": false,
      "medicalHistory": "clean"
    }
  }'
```

### Create Motor Insurance Assessment
```bash
curl -X POST http://localhost:8009/api/risk/assessments \
  -H "Content-Type: application/json" \
  -d '{
    "applicationId": 2,
    "customerId": 1768213414883,
    "assessmentType": "MOTOR",
    "applicationData": {
      "driverAge": 28,
      "drivingExperience": 5,
      "licenseType": "STANDARD",
      "vehicleAge": 3,
      "engineCC": 1200,
      "claimFrequency": 0,
      "locationRisk": "ZONE_B"
    }
  }'
```

### Get All Assessments
```bash
curl -X GET http://localhost:8009/api/risk/assessments
```

### Get Assessment by ID
```bash
curl -X GET http://localhost:8009/api/risk/assessments/1
```

### Update Assessment
```bash
curl -X PUT http://localhost:8009/api/risk/assessments/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "COMPLETED",
    "reason": "Manual review completed"
  }'
```

### Evaluate Risk Score
```bash
curl -X POST http://localhost:8009/api/risk/rules/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "riskScore": 45,
    "insuranceType": "health"
  }'
```

---

## Notes
- All dates are in ISO 8601 format with UTC timezone
- Ensure MySQL is running before testing
- Database: `riskguard_risk`
- Default credentials: username=`root`, password=`root`

