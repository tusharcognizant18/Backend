package com.cts.riskguard.riskengine.service;

import com.cts.riskguard.riskengine.client.UnderwriterServiceClient;
import com.cts.riskguard.riskengine.dto.request.CreateRiskAssessmentRequest;
import com.cts.riskguard.riskengine.dto.request.UpdateRiskAssessmentRequest;
import com.cts.riskguard.riskengine.dto.response.RiskAssessmentResponse;
import com.cts.riskguard.riskengine.entity.RiskAssessment;
import com.cts.riskguard.riskengine.entity.RiskRule;
import com.cts.riskguard.riskengine.repository.RiskAssessmentRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class RiskAssessmentService {

    @Autowired
    private RiskAssessmentRepository riskAssessmentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UnderwriterServiceClient underwriterServiceClient;

    /**
     * Create new risk assessment
     */
    public RiskAssessmentResponse createAssessment(CreateRiskAssessmentRequest request) {

        // Resolve assessmentType: explicit field, or from applicationData, or default to GENERAL
        String assessmentType = request.getAssessmentType();
        if (assessmentType == null || assessmentType.isBlank()) {
            Map<String, Object> appData = request.getApplicationData();
            if (appData != null) {
                Object insType = appData.get("insuranceType");
                if (insType == null) insType = appData.get("productType");
                if (insType == null) insType = appData.get("assessmentType");
                if (insType != null) assessmentType = insType.toString();
            }
        }
        if (assessmentType == null || assessmentType.isBlank()) {
            assessmentType = "GENERAL";
        }

        // Calculate risk based on type
        RiskCalculationResult calculationResult = calculateRiskByType(
            assessmentType,
            request.getApplicationData() != null ? request.getApplicationData() : new HashMap<>()
        );

        // Evaluate against rules
        RiskRule matchedRule = findApplicableRule(
            calculationResult.getRiskScore(),
            assessmentType
        );

        // Build riskComponents as JSON string
        String riskComponentsJson = convertToJson(calculationResult.getRiskComponents());

        // Build coverageLimits from matched rule - DYNAMIC based on rule
        Map<String, Object> coverageLimits = new HashMap<>();
        String decision = matchedRule.getDecision() != null ? matchedRule.getDecision() : "REVIEW_REQUIRED";
        coverageLimits.put("coverage", decision.equals("DECLINED") ? "NONE" :
                                       decision.equals("REVIEW_REQUIRED") ? "LIMITED" : "STANDARD");

        // Parse premium factor from rule
        double premiumFactor = 1.0;
        if (matchedRule.getPremium() != null) {
            try {
                String premiumStr = matchedRule.getPremium();
                if (premiumStr.contains("%")) {
                    premiumFactor = 1 + (Double.parseDouble(premiumStr.replaceAll("[^\\d.-]", "")) / 100);
                } else {
                    premiumFactor = Double.parseDouble(premiumStr.replaceAll("[^\\d.-]", ""));
                    if (premiumFactor == 0) premiumFactor = 1.0;
                }
            } catch (Exception e) {
                premiumFactor = 1.0;
            }
        }
        coverageLimits.put("premiumFactor", premiumFactor);

        // Build reason from matched rule - DYNAMIC
        String reason = matchedRule.getLabel() != null ? matchedRule.getLabel() :
                        "Risk assessment completed with " + decision + " decision.";

        // Build rules applied list - DYNAMIC
        List<String> rulesApplied = new ArrayList<>();
        rulesApplied.add(matchedRule.getLabel() != null ? matchedRule.getLabel() : decision);

        // Build exclusions based on risk score
        List<String> exclusions = new ArrayList<>();
        if (calculationResult.getRiskScore() > 70) {
            exclusions.add("Pre-existing conditions (waiting period applies)");
            exclusions.add("High-risk activities");
        }

        // Create entity with DYNAMIC values from matched rule
        RiskAssessment assessment = RiskAssessment.builder()
            .applicationId(request.getApplicationId())
            .customerId(request.getCustomerId())
            .riskScore(calculationResult.getRiskScore())
            .riskLevel(calculationResult.getRiskLevel())
            .assessmentType(assessmentType)
            .riskComponents(riskComponentsJson)
            .coverageLimits(convertToJson(coverageLimits))
            .result(decision)
            .reason(reason)
            .rulesApplied(convertToJson(rulesApplied))
            .exclusions(convertToJson(exclusions))
            .assessedBy("AUTOMATED_SYSTEM")
            .status("COMPLETED")
            .build();

        RiskAssessment saved = riskAssessmentRepository.save(assessment);
        return mapToResponse(saved);
    }

    /**
     * Route to type-specific risk calculator
     */
    private RiskCalculationResult calculateRiskByType(String type, Map<String, Object> data) {
        if (type == null || type.isBlank()) {
            return calculateGeneralRisk(data);
        }
        switch(type.toUpperCase()) {
            case "HEALTH":
                return calculateHealthRisk(data);
            case "MOTOR":
                return calculateMotorRisk(data);
            case "LIFE":
                return calculateLifeRisk(data);
            default:
                return calculateGeneralRisk(data);
        }
    }

    /**
     * HEALTH Insurance Risk Calculation
     */
    private RiskCalculationResult calculateHealthRisk(Map<String, Object> data) {
        Map<String, Object> components = new HashMap<>();
        double score = 0;

        // 1. Age Risk (18% weight)
        Integer age = parseInteger(data.get("age"));
        if (age == null && data.get("dob") != null) {
            age = calculateAge((String) data.get("dob"));
        }
        Integer ageRisk = calculateAgeRisk(age);
        components.put("ageRisk", ageRisk);
        score += ageRisk * 0.18;

        // 2. BMI Risk (22% weight)
        Double bmi = parseDouble(data.get("bmi"));
        if (bmi == null) {
            Double height = parseDouble(data.get("height"));
            Double weight = parseDouble(data.get("weight"));
            if (height != null && weight != null) {
                bmi = weight / ((height / 100) * (height / 100));
            }
        }

        Integer bmiRisk = calculateBMIRisk(bmi);
        String bmiStatus = getBMIStatus(bmi);
        components.put("bmiRisk", bmiRisk);
        components.put("bmiStatus", bmiStatus);
        score += bmiRisk * 0.22;

        // 3. Pre-existing Conditions (25% weight)
        String conditions = (String) data.get("preExistingConditions");
        Integer conditionsRisk = calculateConditionsRisk(conditions);
        Integer conditionCount = countConditions(conditions);
        components.put("preExistingConditionsRisk", conditionsRisk);
        components.put("conditionCount", conditionCount);
        score += conditionsRisk * 0.25;

        // 4. Lifestyle Risk (18% weight)
        Boolean tobacco = parseBoolean(data.get("tobaccoUse"));
        Integer lifestyleRisk = calculateLifestyleRisk(tobacco);
        components.put("lifestyleRisk", lifestyleRisk);
        components.put("tobaccoUse", tobacco != null ? tobacco : false);
        score += lifestyleRisk * 0.18;

        // 5. Medical History (17% weight)
        String medicalHistory = (String) data.get("medicalHistory");
        Integer historyRisk = calculateMedicalHistoryRisk(medicalHistory);
        components.put("medicalHistoryRisk", historyRisk);
        score += historyRisk * 0.17;

        // 6. Comorbidity Multiplier
        double multiplier = calculateComorbidityMultiplier(
            conditionCount, age, tobacco != null && tobacco
        );
        components.put("comorbidityMultiplier", multiplier);
        score = score * multiplier;

        int finalScore = Math.min(100, (int) Math.round(score));
        String riskLevel = getRiskLevel(finalScore);

        return RiskCalculationResult.builder()
            .riskScore(finalScore)
            .riskLevel(riskLevel)
            .riskComponents(components)
            .build();
    }

    /**
     * MOTOR Insurance Risk Calculation
     */
    private RiskCalculationResult calculateMotorRisk(Map<String, Object> data) {
        Map<String, Object> components = new HashMap<>();
        double score = 0;

        // 1. Driver Age Risk (25%)
        Integer driverAge = parseInteger(data.get("driverAge"));
        Integer driverAgeRisk = calculateDriverAgeRisk(driverAge);
        components.put("driverAgeRisk", driverAgeRisk);
        score += driverAgeRisk * 0.25;

        // 2. Driving Experience (20%)
        Integer experience = parseInteger(data.get("drivingExperience"));
        Integer expRisk = calculateExperienceRisk(experience);
        components.put("drivingExperienceRisk", expRisk);
        score += expRisk * 0.20;

        // 3. License Type (10%)
        String licenseType = (String) data.get("licenseType");
        Integer licenseRisk = calculateLicenseRisk(licenseType);
        components.put("licenseTypeRisk", licenseRisk);
        score += licenseRisk * 0.10;

        // 4. Vehicle Age (12%)
        Integer vehicleAge = parseInteger(data.get("vehicleAge"));
        Integer vehicleAgeRisk = calculateVehicleAgeRisk(vehicleAge);
        components.put("vehicleAgeRisk", vehicleAgeRisk);
        score += vehicleAgeRisk * 0.12;

        // 5. Engine CC (8%)
        Integer cc = parseInteger(data.get("vehicleCC"));
        Integer ccRisk = calculateEngineRisk(cc);
        components.put("engineCCRisk", ccRisk);
        score += ccRisk * 0.08;

        // 6. Claim Frequency (15%)
        Integer claims = parseInteger(data.get("claimFrequency"));
        Integer claimRisk = calculateClaimRisk(claims);
        components.put("claimFrequencyRisk", claimRisk);
        score += claimRisk * 0.15;

        // 7. Location (10%)
        String location = (String) data.get("vehicleLocation");
        Integer locationRisk = calculateLocationRisk(location);
        components.put("locationRisk", locationRisk);
        score += locationRisk * 0.10;

        // 8. Driving History Penalty
        String history = (String) data.get("drivingHistory");
        Integer historyPenalty = calculateDrivingHistoryPenalty(history);
        components.put("drivingHistoryPenalty", historyPenalty);
        score += historyPenalty;

        // 9. Motor Multiplier
        double motorMultiplier = calculateMotorMultiplier(driverAge, vehicleAge, cc, claims);
        components.put("motorMultiplier", motorMultiplier);
        score = score * motorMultiplier;

        int finalScore = Math.min(100, (int) Math.round(score));
        String riskLevel = getRiskLevel(finalScore);

        return RiskCalculationResult.builder()
            .riskScore(finalScore)
            .riskLevel(riskLevel)
            .riskComponents(components)
            .build();
    }

    /**
     * LIFE Insurance Risk Calculation
     */
    private RiskCalculationResult calculateLifeRisk(Map<String, Object> data) {
        Map<String, Object> components = new HashMap<>();
        double score = 0;

        // Age (25%), Occupation (20%), Health Status (35%), Lifestyle (20%)
        Integer age = parseInteger(data.get("age"));
        Integer ageRisk = calculateAgeRisk(age);
        components.put("ageRisk", ageRisk);
        score += ageRisk * 0.25;

        String occupation = (String) data.get("occupation");
        Integer occRisk = calculateOccupationRisk(occupation);
        components.put("occupationRisk", occRisk);
        score += occRisk * 0.20;

        String healthStatus = (String) data.get("healthStatus");
        Integer healthRisk = calculateHealthStatusRisk(healthStatus);
        components.put("healthStatusRisk", healthRisk);
        score += healthRisk * 0.35;

        Boolean tobacco = parseBoolean(data.get("tobaccoUse"));
        Integer lifestyleRisk = calculateLifestyleRisk(tobacco);
        components.put("lifestyleRisk", lifestyleRisk);
        score += lifestyleRisk * 0.20;

        int finalScore = Math.min(100, (int) Math.round(score));
        String riskLevel = getRiskLevel(finalScore);

        return RiskCalculationResult.builder()
            .riskScore(finalScore)
            .riskLevel(riskLevel)
            .riskComponents(components)
            .build();
    }

    /**
     * General Risk Calculation (fallback)
     */
    private RiskCalculationResult calculateGeneralRisk(Map<String, Object> data) {
        return RiskCalculationResult.builder()
            .riskScore(50)
            .riskLevel("MODERATE")
            .riskComponents(new HashMap<>())
            .build();
    }

    // ============== HEALTH RISK HELPER METHODS ==============

    private Integer calculateAgeRisk(Integer age) {
        if (age == null) return 20;
        if (age < 18) return 60;
        if (age < 25) return 35;
        if (age < 35) return 15;
        if (age < 45) return 18;
        if (age < 55) return 28;
        if (age < 65) return 45;
        if (age < 75) return 65;
        return 85;
    }

    private Integer calculateBMIRisk(Double bmi) {
        if (bmi == null) return 15;
        if (bmi < 18.5) return 25;
        if (bmi < 25) return 5;
        if (bmi < 30) return 20;
        if (bmi < 35) return 35;
        return 50;
    }

    private String getBMIStatus(Double bmi) {
        if (bmi == null) return "unknown";
        if (bmi < 18.5) return "underweight";
        if (bmi < 25) return "healthy";
        if (bmi < 30) return "overweight";
        if (bmi < 35) return "obese1";
        return "obese2";
    }

    private Integer calculateConditionsRisk(String conditions) {
        if (conditions == null || conditions.isEmpty()) return 5;
        int score = 0;
        String lower = conditions.toLowerCase();

        if (lower.contains("diabetes")) score += 20;
        if (lower.contains("hypertension") || lower.contains("high blood pressure")) score += 15;
        if (lower.contains("heart") || lower.contains("cardiac")) score += 30;
        if (lower.contains("cancer")) score += 35;
        if (lower.contains("stroke")) score += 25;
        if (lower.contains("asthma")) score += 10;
        if (lower.contains("kidney")) score += 20;
        if (lower.contains("liver")) score += 20;

        return Math.min(score, 50);
    }

    private Integer countConditions(String conditions) {
        if (conditions == null || conditions.isEmpty()) return 0;
        return conditions.split(",").length;
    }

    private Integer calculateLifestyleRisk(Boolean tobacco) {
        int score = 0;
        if (tobacco != null && tobacco) score += 15;
        return score;
    }

    private Integer calculateMedicalHistoryRisk(String history) {
        if (history == null || history.isEmpty()) return 0;
        int score = 0;
        String lower = history.toLowerCase();

        if (lower.contains("surgery")) score += 5;
        if (lower.contains("hospitalization")) score += 10;
        if (lower.contains("chronic")) score += 15;

        return Math.min(score, 50);
    }

    private double calculateComorbidityMultiplier(Integer conditionCount, Integer age, boolean tobacco) {
        double multiplier = 1.0;

        if (conditionCount != null && conditionCount > 2 && age != null && age > 50) {
            multiplier = 1.3;
        } else if (conditionCount != null && conditionCount > 1 && tobacco) {
            multiplier = 1.2;
        } else if (conditionCount != null && conditionCount > 0) {
            multiplier = 1.1;
        }

        return multiplier;
    }

    // ============== MOTOR RISK HELPER METHODS ==============

    private Integer calculateDriverAgeRisk(Integer age) {
        if (age == null) return 20;
        if (age < 20) return 40;
        if (age < 25) return 30;
        if (age < 35) return 15;
        if (age < 50) return 20;
        if (age < 60) return 25;
        return 35;
    }

    private Integer calculateExperienceRisk(Integer years) {
        if (years == null) return 35;
        if (years < 1) return 45;
        if (years < 2) return 35;
        if (years < 5) return 25;
        if (years < 10) return 15;
        return 5;
    }

    private Integer calculateLicenseRisk(String type) {
        if (type == null) return 15;
        switch(type.toLowerCase()) {
            case "2-wheeler": return 30;
            case "commercial": return 25;
            default: return 15;
        }
    }

    private Integer calculateVehicleAgeRisk(Integer age) {
        if (age == null) return 20;
        if (age < 1) return 10;
        if (age < 3) return 12;
        if (age < 7) return 18;
        if (age < 10) return 25;
        if (age < 15) return 30;
        return 35;
    }

    private Integer calculateEngineRisk(Integer cc) {
        if (cc == null) return 15;
        if (cc < 500) return 10;
        if (cc < 1000) return 15;
        if (cc < 1500) return 20;
        return 30;
    }

    private Integer calculateClaimRisk(Integer claims) {
        if (claims == null) return 10;
        if (claims == 0) return 10;
        if (claims == 1) return 20;
        if (claims == 2) return 35;
        return 50;
    }

    private Integer calculateLocationRisk(String location) {
        if (location == null) return 15;
        if (location.equalsIgnoreCase("Zone A")) return 35;
        if (location.equalsIgnoreCase("Zone B")) return 10;
        return 15;
    }

    private Integer calculateDrivingHistoryPenalty(String history) {
        if (history == null || history.isEmpty()) return 0;
        int penalty = 0;
        String lower = history.toLowerCase();

        if (lower.contains("accident")) penalty += 15;
        if (lower.contains("violation") || lower.contains("fine")) penalty += 12;
        if (lower.contains("drunk") || lower.contains("dui")) penalty += 25;

        return penalty;
    }

    private double calculateMotorMultiplier(Integer driverAge, Integer vehicleAge, Integer cc, Integer claims) {
        double multiplier = 1.0;

        if (driverAge != null && driverAge < 25 && claims != null && claims > 0) {
            multiplier = 1.20;
        } else if (vehicleAge != null && vehicleAge > 15 && claims != null && claims > 1) {
            multiplier = 1.15;
        } else if (cc != null && cc > 1500 && driverAge != null && driverAge < 30) {
            multiplier = 1.10;
        }

        return multiplier;
    }

    // ============== LIFE RISK HELPER METHODS ==============

    private Integer calculateOccupationRisk(String occupation) {
        if (occupation == null) return 15;
        String lower = occupation.toLowerCase();
        if (lower.contains("hazardous") || lower.contains("dangerous")) return 35;
        if (lower.contains("manual") || lower.contains("labor")) return 25;
        return 10;
    }

    private Integer calculateHealthStatusRisk(String status) {
        if (status == null) return 20;
        String lower = status.toLowerCase();
        if (lower.contains("poor") || lower.contains("critical")) return 45;
        if (lower.contains("fair")) return 30;
        if (lower.contains("excellent") || lower.contains("good")) return 10;
        return 20;
    }

    // ============== GENERAL HELPER METHODS ==============

    private String getRiskLevel(Integer score) {
        if (score <= 25) return "LOW";
        if (score <= 50) return "MODERATE";
        if (score <= 75) return "ELEVATED";
        return "HIGH";
    }

    private Integer calculateAge(String dob) {
        if (dob == null) return null;
        try {
            LocalDate birthDate = LocalDate.parse(dob);
            return Period.between(birthDate, LocalDate.now()).getYears();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Find applicable rule based on risk score and assessment type.
     * SINGLE SOURCE OF TRUTH: Fetches rules ONLY from Underwriter Service (underwriter_rules table).
     * No fallback - underwriter_rules is the only source.
     */
    private RiskRule findApplicableRule(Integer riskScore, String assessmentType) {
        String type = (assessmentType != null) ? assessmentType.toLowerCase() : "general";

        // Fetch rules from Underwriter Service (SINGLE SOURCE OF TRUTH)
        try {
            List<Map<String, Object>> underwriterRules = underwriterServiceClient.getAllRules();
            if (underwriterRules != null && !underwriterRules.isEmpty()) {
                // Find matching rule from underwriter_rules
                for (Map<String, Object> ruleMap : underwriterRules) {
                    String productType = (String) ruleMap.get("productType");
                    if (productType != null && productType.equalsIgnoreCase(type)) {
                        Integer scoreMin = parseInteger(ruleMap.get("scoreMin"));
                        Integer scoreMax = parseInteger(ruleMap.get("scoreMax"));

                        if (scoreMin != null && scoreMax != null &&
                            riskScore >= scoreMin && riskScore <= scoreMax) {
                            // Convert to RiskRule object
                            return RiskRule.builder()
                                .id(parseLong(ruleMap.get("id")))
                                .productType(productType)
                                .label((String) ruleMap.get("label"))
                                .scoreMin(scoreMin)
                                .scoreMax(scoreMax)
                                .decision((String) ruleMap.get("decision"))
                                .premium((String) ruleMap.get("premium"))
                                .ageLimit(parseInteger(ruleMap.get("ageLimit")))
                                .maxRiskScore(parseInteger(ruleMap.get("maxRiskScore")))
                                .autoApproveThreshold(parseInteger(ruleMap.get("autoApproveThreshold")))
                                .build();
                        }
                    }
                }
                log.info("No matching rule found in underwriter_rules for type: {} and score: {}", type, riskScore);
            }
        } catch (Exception e) {
            log.error("Failed to fetch rules from Underwriter Service: {}", e.getMessage());
        }

        // Default rule if no matching rule found
        return RiskRule.builder()
            .decision("REVIEW_REQUIRED")
            .label("No matching rule - Manual review required")
            .premium("1.0")
            .build();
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

    // ============== RETRIEVE METHODS ==============

    public RiskAssessmentResponse getAssessmentById(Long id) {
        return riskAssessmentRepository.findById(id)
            .map(this::mapToResponse)
            .orElseThrow(() -> new RuntimeException("Assessment not found"));
    }

    public RiskAssessmentResponse getByApplicationId(Long applicationId) {
        RiskAssessment assessment = riskAssessmentRepository
            .findFirstByApplicationIdOrderByCreatedAtDesc(applicationId);
        if (assessment == null) {
            throw new RuntimeException("Assessment not found for application");
        }
        return mapToResponse(assessment);
    }

    public List<RiskAssessmentResponse> getByCustomerId(Long customerId) {
        return riskAssessmentRepository.findByCustomerId(customerId)
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<RiskAssessmentResponse> getAll() {
        return riskAssessmentRepository.findAll()
            .stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public RiskAssessmentResponse updateAssessment(Long id, UpdateRiskAssessmentRequest request) {
        RiskAssessment assessment = riskAssessmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assessment not found"));

        if (request.getStatus() != null) {
            assessment.setStatus(request.getStatus());
        }
        if (request.getReason() != null) {
            assessment.setReason(request.getReason());
        }

        RiskAssessment updated = riskAssessmentRepository.save(assessment);
        return mapToResponse(updated);
    }

    // ============== MAPPING METHODS ==============

    private RiskAssessmentResponse mapToResponse(RiskAssessment entity) {
        try {
            Map<String, Object> components = objectMapper.readValue(
                entity.getRiskComponents(), new TypeReference<Map<String, Object>>() {}
            );
            Map<String, Object> coverage = objectMapper.readValue(
                entity.getCoverageLimits(), new TypeReference<Map<String, Object>>() {}
            );
            List<String> rules = objectMapper.readValue(
                entity.getRulesApplied(), new TypeReference<List<String>>() {}
            );
            List<String> exclusions = objectMapper.readValue(
                entity.getExclusions(), new TypeReference<List<String>>() {}
            );

            return RiskAssessmentResponse.builder()
                .id(entity.getId())
                .applicationId(entity.getApplicationId())
                .customerId(entity.getCustomerId())
                .riskScore(entity.getRiskScore())
                .riskLevel(entity.getRiskLevel())
                .riskComponents(components)
                .assessmentType(entity.getAssessmentType())
                .result(entity.getResult())
                .reason(entity.getReason())
                .assessmentDate(entity.getAssessmentDate())
                .assessedBy(entity.getAssessedBy())
                .status(entity.getStatus())
                .coverageLimits(coverage)
                .rulesApplied(rules)
                .exclusions(exclusions)
                .createdAt(entity.getCreatedAt())
                .build();
        } catch (Exception e) {
            throw new RuntimeException("Error mapping entity to response", e);
        }
    }

    private String convertToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error converting to JSON", e);
        }
    }

    private Integer parseInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Double) return ((Double) value).intValue();
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Double parseDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Boolean parseBoolean(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return false;
    }
}

