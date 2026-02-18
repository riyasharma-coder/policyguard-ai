package com.policyguard.policyguard_ai.controller;

import com.policyguard.policyguard_ai.model.Violation;
import com.policyguard.policyguard_ai.repository.ViolationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance")
public class ComplianceController {

    private final ViolationRepository violationRepo;

    public ComplianceController(ViolationRepository violationRepo) {
        this.violationRepo = violationRepo;
    }

    // 1. Get all violations found by the AI
    @GetMapping("/violations")
    public List<Violation> getAllViolations() {
        return violationRepo.findAll();
    }

    // 2. Get violations for a specific employee
    @GetMapping("/violations/employee/{name}")
    public List<Violation> getViolationsByEmployee(@PathVariable String name) {
        return violationRepo.findByEmployeeNameContainingIgnoreCase(name);
    }

    // 3. Human-in-the-loop: Update violation status (e.g., RESOLVED, DISMISSED)
    @PatchMapping("/violations/{id}/status")
    public Violation updateStatus(@PathVariable Long id, @RequestParam String status) {
        Violation violation = violationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Violation not found"));

        violation.setStatus(status.toUpperCase());
        return violationRepo.save(violation);
    }
}