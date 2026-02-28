package com.cts.riskguard.riskengine.controller;

import com.cts.riskguard.riskengine.dto.request.CreateRiskAssessmentRequest;
import com.cts.riskguard.riskengine.dto.request.UpdateRiskAssessmentRequest;
import com.cts.riskguard.riskengine.dto.response.RiskAssessmentResponse;
import com.cts.riskguard.riskengine.service.RiskAssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk/assessments")
public class RiskAssessmentController {

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    @PostMapping
    public ResponseEntity<RiskAssessmentResponse> createAssessment(
            @RequestBody CreateRiskAssessmentRequest request) {
        RiskAssessmentResponse response = riskAssessmentService.createAssessment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RiskAssessmentResponse>> getAllAssessments() {
        return ResponseEntity.ok(riskAssessmentService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RiskAssessmentResponse> getAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(riskAssessmentService.getAssessmentById(id));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<RiskAssessmentResponse> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(riskAssessmentService.getByApplicationId(applicationId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<RiskAssessmentResponse>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(riskAssessmentService.getByCustomerId(customerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RiskAssessmentResponse> updateAssessment(
            @PathVariable Long id,
            @RequestBody UpdateRiskAssessmentRequest request) {
        return ResponseEntity.ok(riskAssessmentService.updateAssessment(id, request));
    }
}

