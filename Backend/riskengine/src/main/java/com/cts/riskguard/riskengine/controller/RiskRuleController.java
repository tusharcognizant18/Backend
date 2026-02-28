package com.cts.riskguard.riskengine.controller;

import com.cts.riskguard.riskengine.dto.request.RiskEvaluationRequest;
import com.cts.riskguard.riskengine.dto.request.UpdateRiskRuleRequest;
import com.cts.riskguard.riskengine.dto.response.RiskDecisionResponse;
import com.cts.riskguard.riskengine.dto.response.RiskRuleResponse;
import com.cts.riskguard.riskengine.service.RiskRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PutMapping("/{id}")
    public ResponseEntity<RiskRuleResponse> updateRule(
            @PathVariable Long id,
            @RequestBody UpdateRiskRuleRequest request) {
        return ResponseEntity.ok(riskRuleService.updateRule(id, request));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<RiskDecisionResponse> evaluateRisk(@RequestBody RiskEvaluationRequest request) {
        return ResponseEntity.ok(riskRuleService.evaluateRiskScore(request));
    }
}

