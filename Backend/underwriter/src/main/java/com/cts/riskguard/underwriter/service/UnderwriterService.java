package com.cts.riskguard.underwriter.service;

import com.cts.riskguard.underwriter.dto.*;
import com.cts.riskguard.underwriter.entity.*;
import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import com.cts.riskguard.underwriter.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for underwriter operations including decisions, preferences, rules, and profiles.
 */
@Service
@Slf4j
@Transactional
public class UnderwriterService {

    @Autowired
    private UnderwritingDecisionRepository underwritingDecisionRepository;

    @Autowired
    private UnderwriterPreferenceRepository underwriterPreferenceRepository;

    @Autowired
    private UnderwriterRuleRepository underwriterRuleRepository;

    @Autowired
    private UnderwriterRepository underwriterRepository;


    public DecisionResponse saveDecision(Long underwriterId, DecisionRequest request) {
        log.info("Saving decision for underwriter: {}, application: {}", underwriterId, request.getApplicationId());

        UnderwritingDecision decision = new UnderwritingDecision();
        decision.setUnderwriterId(underwriterId);
        decision.setApplicationId(request.getApplicationId() != null ? request.getApplicationId() : 0L);
        decision.setCustomerId(request.getCustomerId() != null ? request.getCustomerId() : 0L);
        decision.setRiskScore(request.getRiskScore());

        // Resolve decision from either "decision" or "status" field
        String resolvedDecision = request.getResolvedDecision();
        if (resolvedDecision == null || resolvedDecision.isBlank()) {
            throw new IllegalArgumentException("Decision is required (send 'decision' or 'status' field)");
        }

        try {
            DecisionEnum decisionEnum = DecisionEnum.valueOf(resolvedDecision.toUpperCase());
            decision.setDecision(decisionEnum);
        } catch (IllegalArgumentException e) {
            log.error("Invalid decision value: {}", resolvedDecision);
            throw new IllegalArgumentException("Invalid decision. Must be one of: APPROVED, DECLINED, REVIEW_REQUIRED, PENDING_REVIEW");
        }

        // Resolve reason from either "reason" or "decisionReason" field
        decision.setReason(request.getResolvedReason());
        decision.setPremiumAdjustment(request.getPremiumAdjustment());
        decision.setDecisionDate(LocalDateTime.now());

        UnderwritingDecision savedDecision = underwritingDecisionRepository.save(decision);
        log.info("Decision saved with ID: {}", savedDecision.getId());

        return mapToDecisionResponse(savedDecision);
    }

    /**
     * Get decision history for an underwriter.
     *
     * @param underwriterId the underwriter ID
     * @return list of decisions ordered by date descending
     */
    public List<DecisionResponse> getHistory(Long underwriterId) {
        log.info("Fetching decision history for underwriter: {}", underwriterId);
        List<UnderwritingDecision> decisions =
            underwritingDecisionRepository.findByUnderwriterIdOrderByDecisionDateDesc(underwriterId);
        return decisions.stream()
                .map(this::mapToDecisionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all decisions (admin view).
     *
     * @return list of all decisions
     */
    public List<DecisionResponse> getAllDecisions() {
        log.info("Fetching all decisions");
        return underwritingDecisionRepository.findAll().stream()
                .map(this::mapToDecisionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get decisions by application ID.
     *
     * @param applicationId the application ID
     * @return list of decisions for the application
     */
    public List<DecisionResponse> getDecisionsByApplicationId(Long applicationId) {
        log.info("Fetching decisions for application: {}", applicationId);
        return underwritingDecisionRepository.findByApplicationId(applicationId).stream()
                .map(this::mapToDecisionResponse)
                .collect(Collectors.toList());
    }

    // ============== Preference Management ==============

    /**
     * Get preferences for an underwriter, creating default if none exist.
     *
     * @param underwriterId the underwriter ID
     * @return the preference response
     */
    public PreferenceResponse getPreferences(Long underwriterId) {
        log.info("Fetching preferences for underwriter: {}", underwriterId);
        UnderwriterPreference preference = underwriterPreferenceRepository
                .findByUnderwriterId(underwriterId)
                .orElseGet(() -> {
                    log.info("Creating default preferences for underwriter: {}", underwriterId);
                    UnderwriterPreference newPref = new UnderwriterPreference();
                    newPref.setUnderwriterId(underwriterId);
                    newPref.setAutoApproveThreshold(30);
                    newPref.setRiskAssessmentLevel("comprehensive");
                    newPref.setDecisionTemplates("standard");
                    newPref.setCaseAssignmentMethod("round-robin");
                    return underwriterPreferenceRepository.save(newPref);
                });
        return mapToPreferenceResponse(preference);
    }

    /**
     * Update preferences for an underwriter.
     *
     * @param underwriterId the underwriter ID
     * @param request the preference request
     * @return the updated preference response
     */
    public PreferenceResponse updatePreferences(Long underwriterId, PreferenceRequest request) {
        log.info("Updating preferences for underwriter: {}", underwriterId);
        UnderwriterPreference preference = underwriterPreferenceRepository
                .findByUnderwriterId(underwriterId)
                .orElseGet(() -> {
                    UnderwriterPreference newPref = new UnderwriterPreference();
                    newPref.setUnderwriterId(underwriterId);
                    // Set default values for new preference
                    newPref.setAutoApproveThreshold(30);
                    newPref.setRiskAssessmentLevel("comprehensive");
                    newPref.setDecisionTemplates("standard");
                    newPref.setCaseAssignmentMethod("round-robin");
                    return newPref;
                });

        // Update only if provided in request
        if (request.getAutoApproveThreshold() != null) {
            preference.setAutoApproveThreshold(request.getAutoApproveThreshold());
        }
        if (request.getRiskAssessmentLevel() != null) {
            preference.setRiskAssessmentLevel(request.getRiskAssessmentLevel());
        }
        if (request.getDecisionTemplates() != null) {
            preference.setDecisionTemplates(request.getDecisionTemplates());
        }
        if (request.getCaseAssignmentMethod() != null) {
            preference.setCaseAssignmentMethod(request.getCaseAssignmentMethod());
        }

        UnderwriterPreference saved = underwriterPreferenceRepository.save(preference);
        log.info("Preferences updated for underwriter: {}", underwriterId);
        return mapToPreferenceResponse(saved);
    }

    // ============== Rule Management ==============

    /**
     * Get ALL decision rules (global rules for dashboard and settings).
     */
    public List<RuleResponse> getAllRules() {
        log.info("Fetching all underwriter rules");
        return underwriterRuleRepository.findAll().stream()
                .map(this::mapToRuleResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all rules for an underwriter.
     * @param underwriterId the underwriter ID
     * @return list of rules
     */
    public List<RuleResponse> getRules(Long underwriterId) {
        log.info("Fetching rules for underwriter: {}", underwriterId);
        return underwriterRuleRepository.findByUnderwriterId(underwriterId).stream()
                .map(this::mapToRuleResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific rule by ID.
     * @param ruleId the rule ID
     * @return the rule response
     */
    public RuleResponse getRuleById(Long ruleId) {
        log.info("Fetching rule with ID: {}", ruleId);
        UnderwriterRule rule = underwriterRuleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Rule not found with ID: " + ruleId));
        return mapToRuleResponse(rule);
    }

    /**
     * Update a rule (ONLY UPDATE, NO CREATE/DELETE).
     * @param ruleId the rule ID
     * @param request the rule request
     * @return the updated rule response
     */
    public RuleResponse updateRule(Long ruleId, RuleRequest request) {
        log.info("Updating rule with ID: {}", ruleId);
        UnderwriterRule rule = underwriterRuleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Rule not found with ID: " + ruleId));

        if (request.getLabel() != null) rule.setLabel(request.getLabel());
        if (request.getProductType() != null) rule.setProductType(request.getProductType());
        if (request.getScoreMin() != null) rule.setScoreMin(request.getScoreMin());
        if (request.getScoreMax() != null) rule.setScoreMax(request.getScoreMax());
        if (request.getDecision() != null) rule.setDecision(request.getDecision());
        if (request.getPremium() != null) rule.setPremium(request.getPremium());
        if (request.getRules() != null) {
            try {
                rule.setRules(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(request.getRules()));
            } catch (Exception e) {
                rule.setRules(request.getRules().toString());
            }
        }
        if (request.getAgeLimit() != null) rule.setAgeLimit(request.getAgeLimit());
        if (request.getMaxRiskScore() != null) rule.setMaxRiskScore(request.getMaxRiskScore());
        if (request.getAutoApproveThreshold() != null) rule.setAutoApproveThreshold(request.getAutoApproveThreshold());

        UnderwriterRule updated = underwriterRuleRepository.save(rule);
        log.info("Rule updated with ID: {}", ruleId);
        return mapToRuleResponse(updated);
    }

    /**
     * Get rules by product type for an underwriter.
     * @param underwriterId the underwriter ID
     * @param productType the product type
     * @return list of rules matching the product type
     */
    public List<RuleResponse> getRulesByProductType(Long underwriterId, String productType) {
        log.info("Fetching rules for underwriter: {}, product type: {}", underwriterId, productType);
        return underwriterRuleRepository.findByUnderwriterIdAndProductType(underwriterId, productType).stream()
                .map(this::mapToRuleResponse)
                .collect(Collectors.toList());
    }

    // ============== Underwriter Profile Management ==============

    /**
     * Get underwriter information by ID.
     *
     * @param id the underwriter ID
     * @return the underwriter response
     */
    public UnderwriterResponse getUnderwriterById(Long id) {
        log.info("Fetching underwriter with ID: {}", id);
        Underwriter underwriter = underwriterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Underwriter not found with ID: " + id));
        return mapToUnderwriterResponse(underwriter);
    }

    /**
     * Get all underwriters.
     *
     * @return list of all underwriters
     */
    public List<UnderwriterResponse> getAllUnderwriters() {
        log.info("Fetching all underwriters");
        return underwriterRepository.findAll().stream()
                .map(this::mapToUnderwriterResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update underwriter profile (admin only).
     *
     * @param id the underwriter ID
     * @param request the update request
     * @return the updated underwriter response
     */
    public UnderwriterResponse updateUnderwriter(Long id, UnderwriterUpdateRequest request) {
        log.info("Updating underwriter with ID: {}", id);
        Underwriter underwriter = underwriterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Underwriter not found with ID: " + id));

        if (request.getName() != null) {
            underwriter.setName(request.getName());
        }
        if (request.getEmail() != null) {
            underwriter.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            underwriter.setPhone(request.getPhone());
        }
        if (request.getDepartment() != null) {
            underwriter.setDepartment(request.getDepartment());
        }
        if (request.getExperience() != null) {
            underwriter.setExperience(request.getExperience());
        }

        Underwriter updated = underwriterRepository.save(underwriter);
        log.info("Underwriter updated with ID: {}", id);
        return mapToUnderwriterResponse(updated);
    }

    // ============== Dashboard Statistics ==============

    /**
     * Get dashboard statistics for an underwriter.
     *
     * @param underwriterId the underwriter ID
     * @return the dashboard stats response
     */
    public DashboardStatsResponse getDashboardStats(Long underwriterId) {
        log.info("Fetching dashboard stats for underwriter: {}", underwriterId);

        List<UnderwritingDecision> decisions =
            underwritingDecisionRepository.findByUnderwriterId(underwriterId);

        long approved = decisions.stream()
                .filter(d -> d.getDecision() == DecisionEnum.APPROVED)
                .count();

        long declined = decisions.stream()
                .filter(d -> d.getDecision() == DecisionEnum.DECLINED)
                .count();

        long reviewRequired = decisions.stream()
                .filter(d -> d.getDecision() == DecisionEnum.REVIEW_REQUIRED)
                .count();

        double avgProcessingTime = decisions.isEmpty() ? 0.0 :
            decisions.stream()
                    .mapToLong(d -> java.time.temporal.ChronoUnit.MINUTES.between(
                            d.getCreatedAt(), d.getDecisionDate()))
                    .average()
                    .orElse(0.0);

        DashboardStatsResponse response = new DashboardStatsResponse();
        response.setTotalApplicationsReviewed((long) decisions.size());
        response.setPendingApplications(reviewRequired);
        response.setApprovedCount(approved);
        response.setDeclinedCount(declined);
        response.setAverageProcessingTime(avgProcessingTime);

        return response;
    }

    // ============== Helper Methods for Mapping ==============

    private DecisionResponse mapToDecisionResponse(UnderwritingDecision decision) {
        return new DecisionResponse(
                decision.getId(),
                decision.getApplicationId(),
                decision.getUnderwriterId(),
                decision.getDecision().toString(),
                decision.getReason(),
                decision.getPremiumAdjustment(),
                decision.getCreatedAt()
        );
    }

    private PreferenceResponse mapToPreferenceResponse(UnderwriterPreference preference) {
        return PreferenceResponse.builder()
                .id(preference.getId())
                .underwriterId(preference.getUnderwriterId())
                .autoApproveThreshold(preference.getAutoApproveThreshold())
                .riskAssessmentLevel(preference.getRiskAssessmentLevel())
                .decisionTemplates(preference.getDecisionTemplates())
                .caseAssignmentMethod(preference.getCaseAssignmentMethod())
                .build();
    }

    private RuleResponse mapToRuleResponse(UnderwriterRule rule) {
        List<String> rulesList = new java.util.ArrayList<>();
        if (rule.getRules() != null && !rule.getRules().isBlank()) {
            try {
                rulesList = new com.fasterxml.jackson.databind.ObjectMapper()
                        .readValue(rule.getRules(), new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
            } catch (Exception e) {
                // Fallback: treat as single-line rule
                rulesList = List.of(rule.getRules());
            }
        }
        return RuleResponse.builder()
                .id(rule.getId())
                .underwriterId(rule.getUnderwriterId())
                .label(rule.getLabel())
                .productType(rule.getProductType())
                .scoreMin(rule.getScoreMin())
                .scoreMax(rule.getScoreMax())
                .decision(rule.getDecision())
                .premium(rule.getPremium())
                .rules(rulesList)
                .ageLimit(rule.getAgeLimit())
                .maxRiskScore(rule.getMaxRiskScore())
                .autoApproveThreshold(rule.getAutoApproveThreshold())
                .createdAt(rule.getCreatedAt())
                .build();
    }

    private UnderwriterResponse mapToUnderwriterResponse(Underwriter underwriter) {
        return new UnderwriterResponse(
                underwriter.getId(),
                underwriter.getName(),
                underwriter.getEmail(),
                underwriter.getPhone(),
                underwriter.getDepartment(),
                underwriter.getExperience()
        );
    }
}

