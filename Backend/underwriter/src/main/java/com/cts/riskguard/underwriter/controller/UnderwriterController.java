package com.cts.riskguard.underwriter.controller;

import com.cts.riskguard.underwriter.dto.*;
import com.cts.riskguard.underwriter.service.ApplicationService;
import com.cts.riskguard.underwriter.service.UnderwriterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for underwriter operations.
 */
@RestController
@RequestMapping("/api")
@Slf4j
@Validated
public class UnderwriterController {

    @Autowired
    private UnderwriterService underwriterService;

    @Autowired
    private ApplicationService applicationService;

    /**
     * Extract userId from request attribute set by JwtRequestFilter.
     * If not present, returns default userId 1L for testing without authentication.
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        // Return default userId for testing/development without JWT authentication
        return 1L;
    }

    // ============== Underwriter Profile Endpoints ==============

    /**
     * GET /api/underwriters/{id} - Get underwriter info.
     */
    @GetMapping("/underwriters/{id}")
    public ResponseEntity<UnderwriterResponse> getUnderwriter(@PathVariable Long id) {
        log.info("Fetching underwriter with ID: {}", id);
        UnderwriterResponse response = underwriterService.getUnderwriterById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/underwriters - List all underwriters.
     */
    @GetMapping("/underwriters")
    public ResponseEntity<List<UnderwriterResponse>> getAllUnderwriters() {
        log.info("Fetching all underwriters");
        List<UnderwriterResponse> response = underwriterService.getAllUnderwriters();
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/underwriters/{id} - Update profile (admin only).
     */
    @PutMapping("/underwriters/{id}")
    public ResponseEntity<UnderwriterResponse> updateUnderwriter(
            @PathVariable Long id,
            @Valid @RequestBody UnderwriterUpdateRequest request,
            HttpServletRequest httpRequest) {
        log.info("Updating underwriter with ID: {}", id);
        Long userId = getUserIdFromRequest(httpRequest);
        UnderwriterResponse response = underwriterService.updateUnderwriter(id, request);
        return ResponseEntity.ok(response);
    }

    // ============== Preferences Endpoints ==============

    /**
     * GET /api/underwriter-preferences - Get all preferences (admin view).
     */
    @GetMapping("/underwriter-preferences")
    public ResponseEntity<List<PreferenceResponse>> getAllPreferences(HttpServletRequest request) {
        log.info("Fetching all preferences");
        Long userId = getUserIdFromRequest(request);
        // In real implementation, verify user is admin
        List<PreferenceResponse> allPrefs = underwriterService.getAllUnderwriters().stream()
                .map(u -> underwriterService.getPreferences(u.getId()))
                .toList();
        return ResponseEntity.ok(allPrefs);
    }

    /**
     * GET /api/underwriter-preferences/{id} - Get my preferences.
     */
    @GetMapping("/underwriter-preferences/{id}")
    public ResponseEntity<PreferenceResponse> getPreferences(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("Fetching preferences for underwriter: {}", id);
        Long userId = getUserIdFromRequest(request);
        PreferenceResponse response = underwriterService.getPreferences(id);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/underwriter-preferences - Create preferences for a new underwriter.
     */
    @PostMapping("/underwriter-preferences")
    public ResponseEntity<PreferenceResponse> createPreferences(
            @Valid @RequestBody PreferenceRequest request,
            HttpServletRequest httpRequest) {
        log.info("Creating preferences");
        Long userId = getUserIdFromRequest(httpRequest);
        // Create default preferences with the provided request data
        PreferenceResponse response = underwriterService.updatePreferences(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PUT /api/underwriter-preferences/{id} - Update my preferences.
     */
    @PutMapping("/underwriter-preferences/{id}")
    public ResponseEntity<PreferenceResponse> updatePreferences(
            @PathVariable Long id,
            @Valid @RequestBody PreferenceRequest request,
            HttpServletRequest httpRequest) {
        log.info("Updating preferences for underwriter: {}", id);
        Long userId = getUserIdFromRequest(httpRequest);
        PreferenceResponse response = underwriterService.updatePreferences(id, request);
        return ResponseEntity.ok(response);
    }

    // ============== Rules Endpoints ==============

    /**
     * GET /api/underwriter-rules - Get all decision rules.
     */
    @GetMapping("/underwriter-rules")
    public ResponseEntity<List<RuleResponse>> getRules(HttpServletRequest request) {
        log.info("Fetching all underwriter rules");
        List<RuleResponse> response = underwriterService.getAllRules();
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/underwriter-rules/{id} - Get specific rule.
     */
    @GetMapping("/underwriter-rules/{id}")
    public ResponseEntity<RuleResponse> getRule(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("Fetching rule with ID: {}", id);
        Long userId = getUserIdFromRequest(request);
        RuleResponse response = underwriterService.getRuleById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/underwriter-rules/{id} - Update rule (ONLY UPDATE, NO CREATE).
     */
    @PutMapping("/underwriter-rules/{id}")
    public ResponseEntity<RuleResponse> updateRule(
            @PathVariable Long id,
            @RequestBody RuleRequest request,
            HttpServletRequest httpRequest) {
        log.info("Updating rule with ID: {}", id);
        Long userId = getUserIdFromRequest(httpRequest);
        RuleResponse response = underwriterService.updateRule(id, request);
        return ResponseEntity.ok(response);
    }

    // ============== Application Review Endpoints ==============

    /**
     * GET /api/underwriter/applications - List applications to review.
     */
    @GetMapping("/underwriter/applications")
    public ResponseEntity<List<ApplicationResponse>> listApplicationsToReview(HttpServletRequest request) {
        log.info("Listing applications for review");
        Long userId = getUserIdFromRequest(request);
        List<ApplicationResponse> applications = applicationService.getApplicationsForReview(userId);
        return ResponseEntity.ok(applications);
    }

    /**
     * GET /api/underwriter/applications/{id} - Get application details.
     */
    @GetMapping("/underwriter/applications/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationDetails(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("Fetching application details for ID: {}", id);
        Long userId = getUserIdFromRequest(request);
        ApplicationResponse application = applicationService.getApplicationDetails(id);
        return ResponseEntity.ok(application);
    }

    /**
     * POST /api/underwriter/applications/{id}/approve - Approve application.
     */
    @PostMapping("/underwriter/applications/{id}/approve")
    public ResponseEntity<DecisionResponse> approveApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequest request,
            HttpServletRequest httpRequest) {
        log.info("Approving application with ID: {}", id);
        Long underwriterId = getUserIdFromRequest(httpRequest);

        DecisionRequest decisionRequest = new DecisionRequest();
        decisionRequest.setApplicationId(id);
        decisionRequest.setDecision(request.getDecision());
        decisionRequest.setReason(request.getReason());
        decisionRequest.setPremiumAdjustment(request.getPremiumAdjustment());

        DecisionResponse response = underwriterService.saveDecision(underwriterId, decisionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/underwriter/applications/{id}/reject - Reject application.
     */
    @PostMapping("/underwriter/applications/{id}/reject")
    public ResponseEntity<DecisionResponse> rejectApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequest request,
            HttpServletRequest httpRequest) {
        log.info("Rejecting application with ID: {}", id);
        Long underwriterId = getUserIdFromRequest(httpRequest);

        DecisionRequest decisionRequest = new DecisionRequest();
        decisionRequest.setApplicationId(id);
        decisionRequest.setDecision(request.getDecision());
        decisionRequest.setReason(request.getReason());
        decisionRequest.setPremiumAdjustment(request.getPremiumAdjustment());

        DecisionResponse response = underwriterService.saveDecision(underwriterId, decisionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/underwriter/dashboard - Dashboard stats.
     */
    @GetMapping("/underwriter/dashboard")
    public ResponseEntity<DashboardStatsResponse> getDashboard(HttpServletRequest request) {
        log.info("Fetching dashboard stats");
        Long underwriterId = getUserIdFromRequest(request);
        DashboardStatsResponse response = underwriterService.getDashboardStats(underwriterId);
        return ResponseEntity.ok(response);
    }

    // ============== Decision Endpoints (Legacy) ==============

    /**
     * GET /api/underwriter/decisions - Get all decisions.
     */
    @GetMapping("/underwriter/decisions")
    public ResponseEntity<List<DecisionResponse>> getAllDecisions(HttpServletRequest request) {
        log.info("Fetching all decisions");
        Long userId = getUserIdFromRequest(request);
        List<DecisionResponse> response = underwriterService.getAllDecisions();
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/underwriter/decisions - Create a decision.
     */
    @PostMapping("/underwriter/decisions")
    public ResponseEntity<DecisionResponse> createDecision(
            @RequestBody DecisionRequest request,
            HttpServletRequest httpRequest) {
        log.info("Creating decision");
        Long underwriterId = getUserIdFromRequest(httpRequest);
        DecisionResponse response = underwriterService.saveDecision(underwriterId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/underwriter/decisions/history - Get decision history for authenticated underwriter.
     */
    @GetMapping("/underwriter/decisions/history")
    public ResponseEntity<List<DecisionResponse>> getDecisionHistory(HttpServletRequest request) {
        log.info("Fetching decision history");
        Long underwriterId = getUserIdFromRequest(request);
        List<DecisionResponse> response = underwriterService.getHistory(underwriterId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/underwriter/decisions/application/{applicationId} - Get decisions for an application.
     */
    @GetMapping("/underwriter/decisions/application/{applicationId}")
    public ResponseEntity<List<DecisionResponse>> getDecisionsByApplication(
            @PathVariable Long applicationId,
            HttpServletRequest request) {
        log.info("Fetching decisions for application: {}", applicationId);
        Long userId = getUserIdFromRequest(request);
        List<DecisionResponse> response = underwriterService.getDecisionsByApplicationId(applicationId);
        return ResponseEntity.ok(response);
    }

    // ============== Exception Handlers ==============

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
        log.error("Illegal argument error: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        log.error("Unexpected error: {}", e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred: " + e.getMessage());
    }
}

