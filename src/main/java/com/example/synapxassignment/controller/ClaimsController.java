package com.example.synapxassignment.controller;

import com.example.synapxassignment.model.*;
import com.example.synapxassignment.service.FnolProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ClaimsController {

    @Autowired
    private FnolProcessingService processingService;

    /**
     * Process FNOL document from raw text
     */
    @PostMapping("/process/text")
    public ClaimsResponse processFnolText(@RequestBody String documentContent) {
        return processDocument(documentContent);
    }

    /**
     * Process FNOL document from file upload
     */
    @PostMapping("/process/file")
    public ClaimsResponse processFnolFile(@RequestParam("file") MultipartFile file) {
        try {
            String documentContent;
            
            if (file.getOriginalFilename() != null && file.getOriginalFilename().endsWith(".pdf")) {
                documentContent = extractTextFromPdf(file.getBytes());
            } else {
                documentContent = new String(file.getBytes());
            }
            
            return processDocument(documentContent);
        } catch (IOException e) {
            return createErrorResponse("Failed to process file: " + e.getMessage());
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Insurance Claims Processing Agent");
    }

    /**
     * Get sample FNOL document
     */
    @GetMapping("/sample")
    public Map<String, String> getSampleDocument() {
        String sampleDocument = """
                FNOL - FIRST NOTICE OF LOSS
                =============================
                
                Policy Information:
                Policy Number: POL-2024-001234
                Policyholder Name: John Smith
                Effective Date: 01/01/2024 to 31/12/2024
                
                Incident Information:
                Date of Incident: 15/01/2025
                Time: 14:30
                Location: 123 Main Street, London, UK
                Description: Vehicle collision at traffic lights. Other vehicle ran red light.
                
                Involved Parties:
                Claimant: John Smith
                Claimant Contact: 07700555555
                Third Parties: ABC Motors Ltd
                
                Asset Details:
                Asset Type: Vehicle
                Asset ID: REG123ABC
                Estimated Damage: 8,500.00
                
                Additional Information:
                Claim Type: Motor
                Attachments: Photographs of damage, Police report
                Initial Estimate: 8,500.00
                """;
        
        return Map.of("sampleDocument", sampleDocument);
    }

    // ==================== Private Helper Methods ====================

    private ClaimsResponse processDocument(String documentContent) {
        // Extract fields
        ExtractedFields extractedFields = processingService.extractFields(documentContent);

        // Identify missing fields
        List<String> missingFields = processingService.identifyMissingFields(extractedFields);

        // Determine route
        String route = processingService.determineRoute(extractedFields, missingFields);

        // Detect fraud flags
        List<String> flags = processingService.detectFlags(extractedFields, documentContent);

        // Generate reasoning
        String reasoning = processingService.generateReasoning(extractedFields, missingFields, route, flags);

        // Create response
        ClaimsResponse response = new ClaimsResponse();
        response.setExtractedFields(extractedFields);
        response.setMissingFields(missingFields);
        response.setRecommendedRoute(route);
        response.setReasoning(reasoning);
        response.setFlags(flags);

        return response;
    }

    private ClaimsResponse createErrorResponse(String errorMessage) {
        ClaimsResponse response = new ClaimsResponse();
        response.setExtractedFields(new ExtractedFields());
        response.setMissingFields(new ArrayList<>());
        response.setRecommendedRoute("Error");
        response.setReasoning("Error processing document: " + errorMessage);
        response.setFlags(new ArrayList<>());
        return response;
    }

    private String extractTextFromPdf(byte[] pdfBytes) throws IOException {
        // Using Apache PDFBox for PDF text extraction
        org.apache.pdfbox.pdmodel.PDDocument document = 
            org.apache.pdfbox.Loader.loadPDF(pdfBytes);
        org.apache.pdfbox.text.PDFTextStripper stripper = 
            new org.apache.pdfbox.text.PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }
}

