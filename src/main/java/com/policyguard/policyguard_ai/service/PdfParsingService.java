package com.policyguard.policyguard_ai.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class PdfParsingService {

    /**
     * Extracts all text from an uploaded PDF file.
     * * @param file The MultipartFile from the controller.
     * @return The raw text content of the PDF.
     * @throws IOException If the file cannot be read.
     */
    public String extractText(MultipartFile file) throws IOException {
        // PDFBox 3.0 uses Loader.loadPDF() to handle byte arrays or files
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            // PDFTextStripper is the engine that converts PDF commands to text
            PDFTextStripper stripper = new PDFTextStripper();

            // Optionally: stripper.setSortByPosition(true);
            // Useful if the PDF has complex multi-column layouts.

            String text = stripper.getText(document);

            // Basic cleanup: remove excessive whitespace
            return text.trim();
        }
    }
}