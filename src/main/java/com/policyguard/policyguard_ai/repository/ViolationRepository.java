package com.policyguard.policyguard_ai.repository;

import com.policyguard.policyguard_ai.model.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ViolationRepository extends JpaRepository<Violation, Long> {

    // Find all violations for a specific rule (useful for reporting)
    List<Violation> findByRuleId(Long ruleId);

    // Find violations by employee name (useful for background checks)
    List<Violation> findByEmployeeNameContainingIgnoreCase(String employeeName);
}