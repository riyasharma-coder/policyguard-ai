package com.policyguard.policyguard_ai.repository;

import com.policyguard.policyguard_ai.model.ComplianceRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceRuleRepository extends JpaRepository<ComplianceRule, Long> {
}