package com.policyguard.policyguard_ai.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ComplianceRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ruleName;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String severity;
}