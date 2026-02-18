package com.policyguard.policyguard_ai.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MonitoringService {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringService.class);
    private static final int PAGE_SIZE = 100;

    private final ScannerService scannerService;

    public MonitoringService(ScannerService scannerService) {
        this.scannerService = scannerService;
    }

    // This runs the scanner automatically every 5 minutes (300,000 milliseconds)
    @Scheduled(fixedRate = 300000)
    public void runPeriodicScan() {
        logger.info("--- Autonomous Compliance Scan Starting ---");

        try {
            // Scan records with pagination to avoid memory issues
            scannerService.scanRecordsPaginated(PageRequest.of(0, PAGE_SIZE));
            logger.info("--- Autonomous Scan Complete ---");
        } catch (Exception e) {
            logger.error("Error during periodic scan: {}", e.getMessage(), e);
        }
    }
}