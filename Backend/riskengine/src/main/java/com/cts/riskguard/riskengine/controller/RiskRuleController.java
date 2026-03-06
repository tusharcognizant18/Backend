package com.cts.riskguard.riskengine.controller;

import com.cts.riskguard.riskengine.dto.request.RiskEvaluationRequest;
import com.cts.riskguard.riskengine.dto.response.RiskDecisionResponse;
import com.cts.riskguard.riskengine.dto.response.RiskRuleResponse;
import com.cts.riskguard.riskengine.service.RiskRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Risk Rule Controller - READ ONLY
 * Rules are managed via Underwriter Service (/api/underwriter-rules)
 * This controller only provides read access to rules from the single source of truth.
 */
@RestController
@RequestMapping("/api/risk/rules")
public class RiskRuleController {

    @Autowired
    private RiskRuleService riskRuleService;

    @GetMapping
    public ResponseEntity<List<RiskRuleResponse>> getAllRules() {
        return ResponseEntity.ok(riskRuleService.getAllRules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RiskRuleResponse> getRule(@PathVariable Long id) {
        return ResponseEntity.ok(riskRuleService.getRuleById(id));
    }

    @GetMapping("/by-type/{productType}")
    public ResponseEntity<List<RiskRuleResponse>> getRulesByType(@PathVariable String productType) {
        return ResponseEntity.ok(riskRuleService.getRulesByProductType(productType));
    }


    @PostMapping("/evaluate")
    public ResponseEntity<RiskDecisionResponse> evaluateRisk(@RequestBody RiskEvaluationRequest request) {
        return ResponseEntity.ok(riskRuleService.evaluateRiskScore(request));
    }
}

