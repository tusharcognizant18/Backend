# UNDERWRITER SERVICE - API DOCUMENTATION

## Base URL
```
http://localhost:8008/api
```

## Authentication
All endpoints (except `/api/auth/*`) require JWT Bearer token in Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## AUTHENTICATION ENDPOINTS

### 1. Generate JWT Token (GET)
```
GET /api/auth/token?userId=1&role=UNDERWRITER
```
**Description:** Generate JWT token for authentication

**Query Parameters:**
- `userId` (optional, default: 1) - User ID
- `role` (optional, default: UNDERWRITER) - User role

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "role": "UNDERWRITER",
  "expiresIn": 86400000,
  "tokenType": "Bearer"
}
```

---

### 2. Generate JWT Token (POST)
```
POST /api/auth/generate-token
```
**Description:** Generate JWT token via POST method

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 1,
  "role": "UNDERWRITER"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "role": "UNDERWRITER",
  "expiresIn": 86400000,
  "tokenType": "Bearer"
}
```

---

### 3. Validate Token
```
POST /api/auth/validate-token
```
**Description:** Validate JWT token

**Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "token": "your-jwt-token-here"
}
```

**Response (Valid):**
```json
{
  "valid": true,
  "userId": 1,
  "role": "UNDERWRITER",
  "message": "Token is valid"
}
```

**Response (Invalid):**
```json
{
  "valid": false,
  "message": "Token is invalid or expired"
}
```

---

## UNDERWRITER PROFILE ENDPOINTS

### 4. Get Underwriter by ID
```
GET /api/underwriters/{id}
```
**Description:** Get underwriter information by ID

**Path Parameters:**
- `id` (required) - Underwriter ID

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "name": "John Underwriter",
  "email": "underwriter@riskguard.com",
  "phone": "9876543212",
  "department": "Health",
  "experience": 5
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token
- `404 Not Found` - Underwriter not found

---

### 5. Get All Underwriters
```
GET /api/underwriters
```
**Description:** Get all underwriters

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "John Underwriter",
    "email": "underwriter@riskguard.com",
    "phone": "9876543212",
    "department": "Health",
    "experience": 5
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 6. Update Underwriter Profile
```
PUT /api/underwriters/{id}
```
**Description:** Update underwriter information

**Path Parameters:**
- `id` (required) - Underwriter ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Underwriter",
  "email": "underwriter@riskguard.com",
  "phone": "9876543212",
  "department": "Health",
  "experience": 6
}
```

**Response:**
```json
{
  "id": 1,
  "name": "John Underwriter",
  "email": "underwriter@riskguard.com",
  "phone": "9876543212",
  "department": "Health",
  "experience": 6
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token
- `404 Not Found` - Underwriter not found

---

## PREFERENCES ENDPOINTS

### 7. Get All Preferences (Admin)
```
GET /api/underwriter-preferences
```
**Description:** Get all underwriter preferences (admin view)

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 1,
    "underwriterId": 1,
    "emailNotifications": true,
    "dailyReportEmail": true
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 8. Get Preferences by ID
```
GET /api/underwriter-preferences/{id}
```
**Description:** Get preferences for a specific underwriter

**Path Parameters:**
- `id` (required) - Underwriter ID

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "underwriterId": 1,
  "emailNotifications": true,
  "dailyReportEmail": true
}
```

**Status Codes:**
- `200 OK` - Success
- `201 Created` - Created default preferences
- `401 Unauthorized` - Missing/invalid token

---

### 9. Create Preferences
```
POST /api/underwriter-preferences
```
**Description:** Create preferences for a new underwriter

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "emailNotifications": true,
  "dailyReportEmail": false
}
```

**Response:**
```json
{
  "id": 1,
  "underwriterId": 1,
  "emailNotifications": true,
  "dailyReportEmail": false
}
```

**Status Codes:**
- `201 Created` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 10. Update Preferences
```
PUT /api/underwriter-preferences/{id}
```
**Description:** Update preferences for an underwriter

**Path Parameters:**
- `id` (required) - Underwriter ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "emailNotifications": true,
  "dailyReportEmail": true
}
```

**Response:**
```json
{
  "id": 1,
  "underwriterId": 1,
  "emailNotifications": true,
  "dailyReportEmail": true
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

## RULES ENDPOINTS

### 11. Get My Rules
```
GET /api/underwriter-rules
```
**Description:** Get all rules for authenticated underwriter

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 1,
    "underwriterId": 1,
    "label": "Health Insurance - Low Risk",
    "productType": "health",
    "scoreMin": 0,
    "scoreMax": 35,
    "decision": "APPROVED",
    "premium": "0.9",
    "rules": "Age between 18-65, No critical pre-existing conditions",
    "ageLimit": 65,
    "maxRiskScore": 30,
    "autoApproveThreshold": 30,
    "createdAt": "2026-02-18T00:00:00"
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 12. Get Specific Rule
```
GET /api/underwriter-rules/{id}
```
**Description:** Get a specific rule by ID

**Path Parameters:**
- `id` (required) - Rule ID

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": 1,
  "underwriterId": 1,
  "label": "Health Insurance - Low Risk",
  "productType": "health",
  "scoreMin": 0,
  "scoreMax": 35,
  "decision": "APPROVED",
  "premium": "0.9",
  "rules": "Age between 18-65, No critical pre-existing conditions",
  "ageLimit": 65,
  "maxRiskScore": 30,
  "autoApproveThreshold": 30,
  "createdAt": "2026-02-18T00:00:00"
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token
- `404 Not Found` - Rule not found

---

### 13. Update Rule (UPDATE ONLY, NO CREATE)
```
PUT /api/underwriter-rules/{id}
```
**Description:** Update existing rule (cannot create new rules via API)

**Path Parameters:**
- `id` (required) - Rule ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "label": "Health Insurance - Low Risk",
  "productType": "health",
  "scoreMin": 0,
  "scoreMax": 35,
  "decision": "APPROVED",
  "premium": "0.9",
  "rulesDescription": "Age between 18-65, No critical pre-existing conditions",
  "ageLimit": 65,
  "maxRiskScore": 30,
  "autoApproveThreshold": 30
}
```

**Response:**
```json
{
  "id": 1,
  "underwriterId": 1,
  "label": "Health Insurance - Low Risk",
  "productType": "health",
  "scoreMin": 0,
  "scoreMax": 35,
  "decision": "APPROVED",
  "premium": "0.9",
  "rules": "Age between 18-65, No critical pre-existing conditions",
  "ageLimit": 65,
  "maxRiskScore": 30,
  "autoApproveThreshold": 30,
  "createdAt": "2026-02-18T00:00:00"
}
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token
- `404 Not Found` - Rule not found

---

## DECISION ENDPOINTS

### 14. Create Decision
```
POST /api/underwriter/decisions
```
**Description:** Create a new underwriting decision

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "applicationId": 1,
  "decision": "APPROVED",
  "reason": "Excellent health profile",
  "premiumAdjustment": 0.8
}
```

**Response:**
```json
{
  "id": 1,
  "applicationId": 1,
  "underwriterId": 1,
  "decision": "APPROVED",
  "reason": "Excellent health profile",
  "premiumAdjustment": 0.8,
  "createdAt": "2026-02-18T00:00:00"
}
```

**Decision Values:** `APPROVED`, `DECLINED`, `REVIEW_REQUIRED`

**Status Codes:**
- `201 Created` - Success
- `400 Bad Request` - Invalid decision value
- `401 Unauthorized` - Missing/invalid token

---

### 15. Get All Decisions
```
GET /api/underwriter/decisions
```
**Description:** Get all decisions (admin view)

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "underwriterId": 1,
    "decision": "APPROVED",
    "reason": "Excellent health profile",
    "premiumAdjustment": 0.8,
    "createdAt": "2026-02-18T00:00:00"
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 16. Get Decision History
```
GET /api/underwriter/decisions/history
```
**Description:** Get decision history for authenticated underwriter (ordered by date DESC)

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 3,
    "applicationId": 3,
    "underwriterId": 1,
    "decision": "DECLINED",
    "reason": "High risk profile",
    "premiumAdjustment": 0.0,
    "createdAt": "2026-02-18T12:45:00"
  },
  {
    "id": 2,
    "applicationId": 2,
    "underwriterId": 1,
    "decision": "REVIEW_REQUIRED",
    "reason": "Moderate risk detected",
    "premiumAdjustment": 1.0,
    "createdAt": "2026-02-18T06:30:00"
  },
  {
    "id": 1,
    "applicationId": 1,
    "underwriterId": 1,
    "decision": "APPROVED",
    "reason": "Excellent health profile",
    "premiumAdjustment": 0.8,
    "createdAt": "2026-02-18T00:00:00"
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 17. Get Decisions by Application
```
GET /api/underwriter/decisions/application/{applicationId}
```
**Description:** Get all decisions for a specific application

**Path Parameters:**
- `applicationId` (required) - Application ID

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
[
  {
    "id": 1,
    "applicationId": 1,
    "underwriterId": 1,
    "decision": "APPROVED",
    "reason": "Excellent health profile",
    "premiumAdjustment": 0.8,
    "createdAt": "2026-02-18T00:00:00"
  }
]
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

## APPLICATION REVIEW ENDPOINTS

### 18. Approve Application
```
POST /api/underwriter/applications/{id}/approve
```
**Description:** Approve an application

**Path Parameters:**
- `id` (required) - Application ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "decision": "APPROVED",
  "reason": "Application approved - excellent profile",
  "premiumAdjustment": 0.8
}
```

**Response:**
```json
{
  "id": 1,
  "applicationId": 1,
  "underwriterId": 1,
  "decision": "APPROVED",
  "reason": "Application approved - excellent profile",
  "premiumAdjustment": 0.8,
  "createdAt": "2026-02-18T00:00:00"
}
```

**Status Codes:**
- `201 Created` - Success
- `400 Bad Request` - Invalid request
- `401 Unauthorized` - Missing/invalid token

---

### 19. Reject Application
```
POST /api/underwriter/applications/{id}/reject
```
**Description:** Reject an application

**Path Parameters:**
- `id` (required) - Application ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "decision": "DECLINED",
  "reason": "Application declined - high risk profile",
  "premiumAdjustment": 0.0
}
```

**Response:**
```json
{
  "id": 2,
  "applicationId": 2,
  "underwriterId": 1,
  "decision": "DECLINED",
  "reason": "Application declined - high risk profile",
  "premiumAdjustment": 0.0,
  "createdAt": "2026-02-18T00:00:00"
}
```

**Status Codes:**
- `201 Created` - Success
- `400 Bad Request` - Invalid request
- `401 Unauthorized` - Missing/invalid token

---

### 20. List Applications to Review
```
GET /api/underwriter/applications
```
**Description:** List applications to review (placeholder - integrate with Application Service)

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```
Applications review list - integrate with Application Service
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

### 21. Get Application Details
```
GET /api/underwriter/applications/{id}
```
**Description:** Get application details (placeholder - integrate with Application Service)

**Path Parameters:**
- `id` (required) - Application ID

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```
Application details - integrate with Application Service
```

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

## DASHBOARD ENDPOINTS

### 22. Get Dashboard Statistics
```
GET /api/underwriter/dashboard
```
**Description:** Get dashboard statistics for authenticated underwriter

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "totalApplicationsReviewed": 3,
  "pendingApplications": 1,
  "approvedCount": 1,
  "declinedCount": 1,
  "averageProcessingTime": 120.5
}
```

**Response Fields:**
- `totalApplicationsReviewed` - Total decisions made
- `pendingApplications` - Decisions with status REVIEW_REQUIRED
- `approvedCount` - Decisions with status APPROVED
- `declinedCount` - Decisions with status DECLINED
- `averageProcessingTime` - Average time in minutes between creation and decision

**Status Codes:**
- `200 OK` - Success
- `401 Unauthorized` - Missing/invalid token

---

## ERROR RESPONSES

### 400 Bad Request
```json
{
  "error": "Bad Request",
  "message": "Invalid decision. Must be one of: APPROVED, DECLINED, REVIEW_REQUIRED",
  "timestamp": "2026-02-18T00:00:00"
}
```

### 401 Unauthorized
```json
{
  "error": "Unauthorized",
  "message": "Invalid or missing JWT token",
  "timestamp": "2026-02-18T00:00:00"
}
```

### 404 Not Found
```json
{
  "error": "Not Found",
  "message": "Underwriter not found with ID: 999",
  "timestamp": "2026-02-18T00:00:00"
}
```

---

## QUICK START GUIDE

### 1. Generate Token
```bash
curl -X GET "http://localhost:8008/api/auth/token?userId=1&role=UNDERWRITER"
```

### 2. Store Token
Copy the `token` value from response

### 3. Use Token in Requests
```bash
curl -X GET "http://localhost:8008/api/underwriters/1" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 4. Create a Decision
```bash
curl -X POST "http://localhost:8008/api/underwriter/decisions" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "applicationId": 1,
    "decision": "APPROVED",
    "reason": "Excellent health profile",
    "premiumAdjustment": 0.8
  }'
```

---

## NOTES

- All timestamps are in ISO 8601 format (UTC)
- JWT tokens expire in 24 hours (86400000 ms)
- CORS is enabled for http://localhost:5173 (React frontend)
- All endpoints use STATELESS session management
- Database: MySQL (riskguard_underwriter)
- Server Port: 8008

