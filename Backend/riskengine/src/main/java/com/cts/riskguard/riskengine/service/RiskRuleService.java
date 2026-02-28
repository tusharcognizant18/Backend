package com.cts.riskguard.riskengine.service;

import com.cts.riskguard.riskengine.dto.request.RiskEvaluationRequest;
import com.cts.riskguard.riskengine.dto.request.UpdateRiskRuleRequest;
import com.cts.riskguard.riskengine.dto.response.RiskDecisionResponse;
import com.cts.riskguard.riskengine.dto.response.RiskRuleResponse;
import com.cts.riskguard.riskengine.entity.RiskRule;
import com.cts.riskguard.riskengine.repository.RiskRuleRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RiskRuleService {

    @Autowired
    private RiskRuleRepository riskRuleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<RiskRuleResponse> getAllRules() {
        return riskRuleRepository.findAll()
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<RiskRuleResponse> getRulesByProductType(String productType) {
        return riskRuleRepository.findByProductType(productType)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public RiskRuleResponse getRuleById(Long id) {
        return riskRuleRepository.findById(id)
            .map(this::mapToResponse)
            .orElseThrow(() -> new RuntimeException("Rule not found"));
    }

    public RiskDecisionResponse evaluateRiskScore(RiskEvaluationRequest request) {
        RiskRule rule = riskRuleRepository.findByProductTypeAndScoreMinLessThanEqualAndScoreMaxGreaterThanEqual(
            request.getInsuranceType().toLowerCase(),
            request.getRiskScore(),
            request.getRiskScore()
        );

        if (rule == null) {
            rule = getDefaultRule(request.getInsuranceType());
        }

        return RiskDecisionResponse.builder()
            .decision(rule.getDecision())
            .reason(rule.getLabel())
            .rulesMatched(parseRulesList(rule.getRules()))
            .build();
    }

    public RiskRuleResponse updateRule(Long id, UpdateRiskRuleRequest request) {
        RiskRule rule = riskRuleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Rule not found"));

        if (request.getScoreMin() != null) rule.setScoreMin(request.getScoreMin());
        if (request.getScoreMax() != null) rule.setScoreMax(request.getScoreMax());
        if (request.getDecision() != null) rule.setDecision(request.getDecision());
        if (request.getPremium() != null) rule.setPremium(request.getPremium());
        if (request.getLabel() != null) rule.setLabel(request.getLabel());
        if (request.getAgeLimit() != null) rule.setAgeLimit(request.getAgeLimit());
        if (request.getMaxRiskScore() != null) rule.setMaxRiskScore(request.getMaxRiskScore());
        if (request.getAutoApproveThreshold() != null) rule.setAutoApproveThreshold(request.getAutoApproveThreshold());
        if (request.getRules() != null) rule.setRules(convertToJson(request.getRules()));

        RiskRule updated = riskRuleRepository.save(rule);
        return mapToResponse(updated);
    }

    private RiskRule getDefaultRule(String productType) {
        return RiskRule.builder()
            .productType(productType)
            .decision("REVIEW_REQUIRED")
            .label("Default Rule")
            .build();
    }

    private RiskRuleResponse mapToResponse(RiskRule rule) {
        return RiskRuleResponse.builder()
            .id(rule.getId())
            .productType(rule.getProductType())
            .label(rule.getLabel())
            .scoreMin(rule.getScoreMin())
            .scoreMax(rule.getScoreMax())
            .decision(rule.getDecision())
            .premium(rule.getPremium())
            .ageLimit(rule.getAgeLimit())
            .maxRiskScore(rule.getMaxRiskScore())
            .autoApproveThreshold(rule.getAutoApproveThreshold())
            .rules(parseRulesList(rule.getRules()))
            .createdAt(rule.getCreatedAt())
            .build();
    }

    private List<String> parseRulesList(String rulesJson) {
        try {
            if (rulesJson == null) return Collections.emptyList();
            return objectMapper.readValue(rulesJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String convertToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error converting to JSON", e);
        }
    }
}

