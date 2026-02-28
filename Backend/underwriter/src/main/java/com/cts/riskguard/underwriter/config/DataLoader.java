package com.cts.riskguard.underwriter.config;

import com.cts.riskguard.underwriter.entity.UnderwriterRule;
import com.cts.riskguard.underwriter.entity.enums.DecisionEnum;
import com.cts.riskguard.underwriter.repository.UnderwriterRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds underwriter decision rules on first startup (if table is empty).
 * These rules define how applications are evaluated based on risk score.
 */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UnderwriterRuleRepository ruleRepository;

    @Override
    public void run(String... args) {
        if (ruleRepository.count() == 0) {
            System.out.println("Seeding underwriter rules...");
            seedRules();
            System.out.println("Underwriter rules seeded successfully.");
        } else {
            System.out.println("Underwriter rules already exist. Skipping seed.");
        }
    }

    private void seedRules() {
        // Health Insurance - Low Risk
        createRule(1L, "Health Insurance - Low Risk", "health", 0, 35,
                DecisionEnum.APPROVED, "0.9",
                "[\"Age between 18-65\", \"No critical pre-existing conditions\", \"Clean medical history\"]",
                65, 30, 30);

        // Health Insurance - Medium Risk
        createRule(1L, "Health Insurance - Medium Risk", "health", 31, 60,
                DecisionEnum.REVIEW_REQUIRED, "1.0",
                "[\"Some pre-existing conditions\", \"Age between 50-70\", \"Moderate medical history\"]",
                75, 60, 40);

        // Health Insurance - High Risk
        createRule(1L, "Health Insurance - High Risk", "health", 61, 100,
                DecisionEnum.DECLINED, "1.5",
                "[\"Critical pre-existing conditions\", \"Age over 70\", \"Poor medical history\"]",
                80, 100, 50);
    }

    private void createRule(Long underwriterId, String label, String productType,
                           Integer scoreMin, Integer scoreMax, DecisionEnum decision,
                           String premium, String rules, Integer ageLimit,
                           Integer maxRiskScore, Integer autoApproveThreshold) {
        UnderwriterRule rule = new UnderwriterRule();
        rule.setUnderwriterId(underwriterId);
        rule.setLabel(label);
        rule.setProductType(productType);
        rule.setScoreMin(scoreMin);
        rule.setScoreMax(scoreMax);
        rule.setDecision(decision);
        rule.setPremium(premium);
        rule.setRules(rules);
        rule.setAgeLimit(ageLimit);
        rule.setMaxRiskScore(maxRiskScore);
        rule.setAutoApproveThreshold(autoApproveThreshold);
        ruleRepository.save(rule);
    }
}
