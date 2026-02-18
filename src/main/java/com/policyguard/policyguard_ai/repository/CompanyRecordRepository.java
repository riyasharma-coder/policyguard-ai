package com.policyguard.policyguard_ai.repository;

import com.policyguard.policyguard_ai.model.CompanyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRecordRepository extends JpaRepository<CompanyRecord, Long> {
}