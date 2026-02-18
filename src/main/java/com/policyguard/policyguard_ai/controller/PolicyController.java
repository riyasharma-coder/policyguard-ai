package com.policyguard.policyguard_ai.controller;

import com.policyguard.policyguard_ai.service.PdfParsingService;
import com.policyguard.policyguard_ai.service.RuleExtractionService;
import com.policyguard.policyguard_ai.service.ScannerService;
import com.policyguard.policyguard_ai.repository.CompanyRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/api/policy")
public class PolicyController {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final String[] ALLOWED_MIME_TYPES = {"application/pdf"};

    private final PdfParsingService pdfService;
    private final RuleExtractionService extractionService;
    private final ScannerService scannerService;
    private final CompanyRecordRepository companyRepo;

    public PolicyController(PdfParsingService pdfService,
                            RuleExtractionService extractionService,
                            ScannerService scannerService,
                            CompanyRecordRepository companyRepo) {
        this.pdfService = pdfService;
        this.extractionService = extractionService;
        this.scannerService = scannerService;
        this.companyRepo = companyRepo;
    }

    @PostMapping("/upload-and-scan")
    public String uploadPolicy(@RequestParam("file") MultipartFile file) throws IOException {
        validatePdfFile(file);

        String text = pdfService.extractText(file);
        extractionService.processAndSave(text);

        int pageSize = 100;
        long totalRecords = companyRepo.count();
        long totalPages = (totalRecords + pageSize - 1) / pageSize;
        
        for (int page = 0; page < totalPages; page++) {
            scannerService.scanRecordsPaginated(PageRequest.of(page, pageSize));
        }

        return "Policy processed and scan complete! Scanned " + totalRecords + " records. Check violations at /api/compliance/violations.";
    }

    private void validatePdfFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }

        String contentType = file.getContentType();
        if (contentType == null || !isAllowedMimeType(contentType)) {
            throw new IllegalArgumentException("Only PDF files are allowed. Provided: " + contentType);
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("File extension must be .pdf");
        }
    }

    private boolean isAllowedMimeType(String contentType) {
        for (String allowed : ALLOWED_MIME_TYPES) {
            if (contentType.equals(allowed)) {
                return true;
            }
        }
        return false;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationError(IllegalArgumentException e) {
        return "Error: " + e.getMessage();
    }
}
