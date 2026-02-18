package com.policyguard.policyguard_ai.service;

import com.policyguard.policyguard_ai.model.ComplianceRule;
import com.policyguard.policyguard_ai.model.CompanyRecord;
import com.policyguard.policyguard_ai.model.Violation;
import com.policyguard.policyguard_ai.repository.CompanyRecordRepository;
import com.policyguard.policyguard_ai.repository.ComplianceRuleRepository;
import com.policyguard.policyguard_ai.repository.ViolationRepository;
// import org.springframework.ai.chat.client.ChatClient; // Temporarily commented for Java upgrade
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@Service
public class ScannerService {

    private static final Logger logger = LoggerFactory.getLogger(ScannerService.class);
    // private final ChatClient chatClient; // Temporarily commented for Java upgrade
    private final ComplianceRuleRepository ruleRepo;
    private final CompanyRecordRepository recordRepo;
    private final ViolationRepository violationRepo;

    public ScannerService(/* ChatClient.Builder builder, */ // Temporarily commented for Java upgrade
                          ComplianceRuleRepository ruleRepo,
                          CompanyRecordRepository recordRepo,
                          ViolationRepository violationRepo) {
        // this.chatClient = builder.build(); // Temporarily commented for Java upgrade
        this.ruleRepo = ruleRepo;
        this.recordRepo = recordRepo;
        this.violationRepo = violationRepo;
    }

    /**
     * Scans all records with pagination to prevent memory issues
     */
    public void scanRecordsPaginated(Pageable pageable) {
        List<ComplianceRule> rules = ruleRepo.findAll();

        if (rules.isEmpty()) {
            logger.warn("No rules found in database. Please upload a policy PDF first.");
            return;
        }

        Page<CompanyRecord> recordPage = recordRepo.findAll(pageable);

        for (CompanyRecord record : recordPage) {
            for (ComplianceRule rule : rules) {
                checkCompliance(record, rule);
            }
        }
    }

    /**
     * Legacy method for backward compatibility - deprecated
     */
    @Deprecated
    public void scanAllRecords(List<CompanyRecord> records) {
        List<ComplianceRule> rules = ruleRepo.findAll();

        if (rules.isEmpty()) {
            logger.warn("No rules found in database. Please upload a policy PDF first.");
            return;
        }

        for (CompanyRecord record : records) {
            for (ComplianceRule rule : rules) {
                checkCompliance(record, rule);
            }
        }
    }

    private void checkCompliance(CompanyRecord record, ComplianceRule rule) {
        // Sanitize input to prevent prompt injection
        String sanitizedRule = sanitizeInput(rule.getRuleName());
        String sanitizedDesc = sanitizeInput(rule.getDescription());
        String sanitizedRecord = sanitizeInput(record.toString());

        String prompt = String.format(
                "### ROLE: Compliance Auditor Specialist\n" +
                        "### RULE TO ENFORCE:\n- Name: %s\n- Requirement: %s\n\n" +
                        "### EMPLOYEE DATA TO AUDIT:\n%s\n\n" +
                        "### TASK:\nDoes the employee data violate the rule? \n" +
                        "- If YES: Provide a brief, 1-sentence explanation of the violation.\n" +
                        "- If NO: Respond ONLY with the word 'COMPLIANT'.",
                sanitizedRule, sanitizedDesc, sanitizedRecord
        );

        try {
            // String result = chatClient.prompt() // Temporarily commented for Java upgrade
            //         .user(prompt)
            //         .call()
            //         .content();

            String result = "COMPLIANT"; // Temporary stub for Java upgrade

            // If the AI finds an issue (doesn't return COMPLIANT)
            if (result != null && !result.toUpperCase().contains("COMPLIANT")) {
                Violation v = new Violation();
                v.setRuleId(rule.getId());
                v.setEmployeeName(record.getEmployeeName());
                v.setJustification(result.trim());
                v.setStatus("PENDING_REVIEW");

                violationRepo.save(v);
                logger.info("Violation detected for employee: {}", record.getEmployeeName());
            }
        } catch (Exception e) {
            logger.error("Error during AI scan for record {}: {}", record.getId(), e.getMessage(), e);
        }
    }

    /**
     * Sanitize user input to prevent prompt injection attacks
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        // Remove or escape potentially dangerous characters
        return input.replaceAll("[^a-zA-Z0-9\\s.,!?\\-]", "")
                    .substring(0, Math.min(input.length(), 2000)); // Limit length
    }
}
