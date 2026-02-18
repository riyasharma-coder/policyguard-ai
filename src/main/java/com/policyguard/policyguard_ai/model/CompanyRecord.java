package com.policyguard.policyguard_ai.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class CompanyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeName;
    private String department;
    private String email;

    // Fields for the AI to audit
    private LocalDate lastBackgroundCheck;
    private Boolean securityTrainingCompleted;
    private String accessLevel; // e.g., "GUEST", "USER", "ADMIN"

    // Helper for the AI Prompt
    @Override
    public String toString() {
        return String.format(
                "Employee: %s, Dept: %s, Training: %s, Background Check: %s, Access: %s",
                employeeName, department, securityTrainingCompleted ? "YES" : "NO",
                lastBackgroundCheck, accessLevel
        );
    }
}