package com.policyguard.policyguard_ai.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Data
public class Violation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long ruleId;
    private String employeeName;

    @Column(columnDefinition = "TEXT")
    private String justification;

    private String status = "PENDING_REVIEW";

    @CreationTimestamp
    private LocalDateTime detectedAt;
}