package com.cts.riskguard.riskengine.service;

import com.cts.riskguard.riskengine.client.UnderwriterServiceClient;
import com.cts.riskguard.riskengine.dto.request.RiskEvaluationRequest;
import com.cts.riskguard.riskengine.dto.response.RiskDecisionResponse;
import com.cts.riskguard.riskengine.dto.response.RiskRuleResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class RiskRuleService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UnderwriterServiceClient underwriterServiceClient;

    /**
     * Get all rules - SINGLE SOURCE OF TRUTH: Fetches ONLY from Underwriter Service.
     */
    public List<RiskRuleResponse> getAllRules() {
        try {
            List<Map<String, Object>> underwriterRules = underwriterServiceClient.getAllRules();
            if (underwriterRules != null && !underwriterRules.isEmpty()) {
                return underwriterRules.stream()
                    .map(this::mapFromUnderwriterRule)
                    .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("Failed to fetch rules from Underwriter Service: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * Get rules by product type - SINGLE SOURCE OF TRUTH: Fetches ONLY from Underwriter Service.
     */
    public List<RiskRuleResponse> getRulesByProductType(String productType) {
        try {
            List<Map<String, Object>> underwriterRules = underwriterServiceClient.getAllRules();
            if (underwriterRules != null) {
                return underwriterRules.stream()
                    .filter(r -> productType.equalsIgnoreCase((String) r.get("productType")))
                    .map(this::mapFromUnderwriterRule)
                    .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("Failed to fetch rules from Underwriter Service: {}", e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * Get rule by ID - SINGLE SOURCE OF TRUTH: Fetches from Underwriter Service.
     */
    public RiskRuleResponse getRuleById(Long id) {
        try {
            List<Map<String, Object>> underwriterRules = underwriterServiceClient.getAllRules();
            if (underwriterRules != null) {
                return underwriterRules.stream()
                    .filter(r -> id.equals(parseLong(r.get("id"))))
                    .map(this::mapFromUnderwriterRule)
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Rule not found with id: " + id));
            }
        } catch (Exception e) {
            log.error("Failed to fetch rules from Underwriter Service: {}", e.getMessage());
        }
        throw new RuntimeException("Rule not found with id: " + id);
    }

    /**
     * Evaluate risk score - SINGLE SOURCE OF TRUTH: Uses ONLY Underwriter Service rules.
     */
    public RiskDecisionResponse evaluateRiskScore(RiskEvaluationRequest request) {
        String productType = request.getInsuranceType().toLowerCase();
        Integer riskScore = request.getRiskScore();

        try {
            List<Map<String, Object>> underwriterRules = underwriterServiceClient.getAllRules();
            if (underwriterRules != null) {
                for (Map<String, Object> ruleMap : underwriterRules) {
                    String ruleProductType = (String) ruleMap.get("productType");
                    if (ruleProductType != null && ruleProductType.equalsIgnoreCase(productType)) {
                        Integer scoreMin = parseInteger(ruleMap.get("scoreMin"));
                        Integer scoreMax = parseInteger(ruleMap.get("scoreMax"));

                        if (scoreMin != null && scoreMax != null &&
                            riskScore >= scoreMin && riskScore <= scoreMax) {
                            return RiskDecisionResponse.builder()
                                .decision((String) ruleMap.get("decision"))
                                .reason((String) ruleMap.get("label"))
                                .rulesMatched(Collections.singletonList((String) ruleMap.get("label")))
                                .build();
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to fetch rules from Underwriter Service: {}", e.getMessage());
        }

        // No matching rule found - return REVIEW_REQUIRED
        return RiskDecisionResponse.builder()
            .decision("REVIEW_REQUIRED")
            .reason("No matching rule found - Manual review required")
            .rulesMatched(Collections.emptyList())
            .build();
    }

    private RiskRuleResponse mapFromUnderwriterRule(Map<String, Object> ruleMap) {
        return RiskRuleResponse.builder()
            .id(parseLong(ruleMap.get("id")))
            .productType((String) ruleMap.get("productType"))
            .label((String) ruleMap.get("label"))
            .scoreMin(parseInteger(ruleMap.get("scoreMin")))
            .scoreMax(parseInteger(ruleMap.get("scoreMax")))
            .decision((String) ruleMap.get("decision"))
            .premium((String) ruleMap.get("premium"))
            .ageLimit(parseInteger(ruleMap.get("ageLimit")))
            .maxRiskScore(parseInteger(ruleMap.get("maxRiskScore")))
            .autoApproveThreshold(parseInteger(ruleMap.get("autoApproveThreshold")))
            .rules(parseRulesList((String) ruleMap.get("rules")))
            .build();
    }

    private Integer parseInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Number) return ((Number) value).longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<String> parseRulesList(String rulesJson) {
        try {
            if (rulesJson == null) return Collections.emptyList();
            return objectMapper.readValue(rulesJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}

