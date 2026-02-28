package com.cts.riskguard.apigateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class GatewayInfoController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> gatewayInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("status", "API Gateway Running");
        info.put("port", 8000);
        info.put("message", "Gateway is operational - use the endpoints below");
        info.put("authServiceEndpoints", new String[]{
            "POST /auth/login - Login",
            "POST /auth/register - Register",
            "POST /auth/verify-otp - Verify OTP",
            "POST /auth/forgot-password - Forgot password",
            "POST /auth/reset-password - Reset password",
            "GET  /auth/me - Get current user"
        });
        info.put("underwriterServiceEndpoints", new String[]{
            "GET  /api/underwriters - List all underwriters",
            "GET  /api/underwriters/{id} - Get underwriter by ID",
            "PUT  /api/underwriters/{id} - Update underwriter",
            "GET  /api/underwriter-preferences - Get all preferences",
            "GET  /api/underwriter-preferences/{id} - Get preferences by ID",
            "POST /api/underwriter-preferences - Create preferences",
            "PUT  /api/underwriter-preferences/{id} - Update preferences",
            "GET  /api/underwriter-rules - Get rules",
            "GET  /api/underwriter-rules/{id} - Get rule by ID",
            "PUT  /api/underwriter-rules/{id} - Update rule",
            "GET  /api/underwriter/decisions - Get decisions",
            "POST /api/underwriter/decisions - Create decision",
            "GET  /api/underwriter/decisions/history - Get decisions history",
            "GET  /api/underwriter/decisions/application/{appId} - Get decisions by application",
            "GET  /api/underwriter/dashboard - Get dashboard stats"
        });
        info.put("applicationServiceEndpoints", new String[]{
            "GET  /api/applications - List all applications (paginated)",
            "GET  /api/applications/{id} - Get application by ID",
            "POST /api/applications - Create application",
            "GET  /api/applications/customer/{customerId} - Get by customer",
            "GET  /api/applications/status/{status} - Get by status",
            "POST /api/applications/{id}/documents/upload - Upload document",
            "GET  /api/applications/{id}/documents - List documents"
        });
        info.put("riskEngineServiceEndpoints", new String[]{
            "GET  /api/risk/assessments - List all assessments",
            "GET  /api/risk/assessments/{id} - Get assessment by ID",
            "POST /api/risk/assessments - Create assessment",
            "PUT  /api/risk/assessments/{id} - Update assessment",
            "GET  /api/risk/assessments/customer/{customerId} - Get by customer",
            "GET  /api/risk/assessments/application/{appId} - Get by application",
            "GET  /api/risk/rules - List all rules",
            "GET  /api/risk/rules/{id} - Get rule by ID",
            "PUT  /api/risk/rules/{id} - Update rule",
            "POST /api/risk/rules/evaluate - Evaluate risk"
        });
        info.put("policyServiceEndpoints", new String[]{
            "GET  /api/policies - List all policies",
            "GET  /api/policies/{policyId} - Get policy by ID",
            "POST /api/policies - Create policy",
            "GET  /api/policies/customer/{customerId} - Get policies by customer",
            "GET  /api/policies/status/{status} - Get policies by status",
            "GET  /api/policies/{policyId}/renewal-dates - Get renewal dates"
        });
        info.put("customerServiceEndpoints", new String[]{
            "GET  /api/customers/profile?id={id} - Get customer by ID",
            "GET  /api/customers/profile?email={email} - Get customer by email",
            "POST /api/customers - Create customer",
            "PUT  /api/customers/{id} - Update customer"
        });
        info.put("productServiceEndpoints", new String[]{
            "GET  /api/products - List all products",
            "GET  /api/products/{id} - Get product by ID",
            "POST /api/products - Create product",
            "PUT  /api/products/{id} - Update product",
            "DELETE /api/products/{id} - Delete product"
        });
        info.put("riskReportServiceEndpoints", new String[]{
            "GET  /api/riskReports - List all risk reports",
            "GET  /api/riskReports/{id} - Get report by ID",
            "POST /api/riskReports - Create report"
        });
        info.put("serviceRegistry", new HashMap<String, String>() {{
            put("AUTH", "port 8081");
            put("CUSTOMER-SERVICE", "port 8002");
            put("APPLICATION-SERVICE", "port 8003");
            put("RISKENGINE-SERVICE", "port 8004");
            put("PRODUCT-SERVICE", "port 8005");
            put("RISK-REPORTS-SERVICE", "port 8006");
            put("POLICY-SERVICE", "port 8007");
            put("UNDERWRITER-SERVICE", "port 8008");
        }});
        info.put("eurekaDashboard", "http://localhost:8761");
        return ResponseEntity.ok(info);
    }
}





