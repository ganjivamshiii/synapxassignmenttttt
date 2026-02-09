package com.example.synapxassignment.service;

import com.example.synapxassignment.model.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FnolProcessingService {

    private static final List<String> MANDATORY_FIELDS = Arrays.asList(
        "policyNumber", "policyholderName", "incidentDate", "incidentLocation",
        "claimantName", "claimType", "assetType", "estimatedDamage"
    );

    private static final List<String> FRAUD_KEYWORDS = Arrays.asList(
        "fraud", "fraudulent", "inconsistent", "staged", "suspicious", 
        "questionable", "doubt", "fabricated", "false"
    );

    /**
     * Process FNOL document and extract all fields
     */
    public ExtractedFields extractFields(String documentContent) {
        ExtractedFields fields = new ExtractedFields();

        // Extract Policy Information
        fields.setPolicyInfo(extractPolicyInfo(documentContent));

        // Extract Incident Information
        fields.setIncidentInfo(extractIncidentInfo(documentContent));

        // Extract Involved Parties
        fields.setInvolvedParties(extractInvolvedParties(documentContent));

        // Extract Asset Details
        fields.setAssetDetails(extractAssetDetails(documentContent));

        // Extract Claim Type
        fields.setClaimType(extractClaimType(documentContent));

        // Extract Attachments
        fields.setAttachments(extractAttachments(documentContent));

        // Extract Initial Estimate
        fields.setInitialEstimate(extractInitialEstimate(documentContent));

        return fields;
    }

    /**
     * Identify missing mandatory fields
     */
    public List<String> identifyMissingFields(ExtractedFields fields) {
        List<String> missingFields = new ArrayList<>();

        // Check policy information
        PolicyInfo policy = fields.getPolicyInfo();
        if (policy == null || isEmpty(policy.getPolicyNumber())) {
            missingFields.add("Policy Number");
        }
        if (policy == null || isEmpty(policy.getPolicyholderName())) {
            missingFields.add("Policyholder Name");
        }
        if (policy == null || isEmpty(policy.getEffectiveDateStart())) {
            missingFields.add("Effective Date Start");
        }

        // Check incident information
        IncidentInfo incident = fields.getIncidentInfo();
        if (incident == null || isEmpty(incident.getDate())) {
            missingFields.add("Incident Date");
        }
        if (incident == null || isEmpty(incident.getLocation())) {
            missingFields.add("Incident Location");
        }
        if (incident == null || isEmpty(incident.getDescription())) {
            missingFields.add("Incident Description");
        }

        // Check involved parties
        InvolvedParties parties = fields.getInvolvedParties();
        if (parties == null || isEmpty(parties.getClaimant())) {
            missingFields.add("Claimant Name");
        }
        if (parties == null || isEmpty(parties.getClaimantContact())) {
            missingFields.add("Claimant Contact");
        }

        // Check asset details
        AssetDetails asset = fields.getAssetDetails();
        if (asset == null || isEmpty(asset.getAssetType())) {
            missingFields.add("Asset Type");
        }
        if (asset == null || isEmpty(asset.getEstimatedDamage())) {
            missingFields.add("Estimated Damage");
        }

        // Check claim type
        if (isEmpty(fields.getClaimType())) {
            missingFields.add("Claim Type");
        }

        // Check attachments
        if (isEmpty(fields.getAttachments())) {
            missingFields.add("Attachments");
        }

        // Check initial estimate
        if (isEmpty(fields.getInitialEstimate())) {
            missingFields.add("Initial Estimate");
        }

        return missingFields;
    }

    /**
     * Determine routing based on rules
     */
    public String determineRoute(ExtractedFields fields, List<String> missingFields) {
        String route = "Standard Processing";

        // Rule 1: Check for missing mandatory fields
        if (!missingFields.isEmpty()) {
            return "Manual Review";
        }

        // Rule 2: Check claim type for injury
        String claimType = fields.getClaimType();
        if (claimType != null && claimType.toLowerCase().contains("injury")) {
            return "Specialist Queue";
        }

        // Rule 3: Check estimated damage amount
        if (fields.getAssetDetails() != null) {
            String damageAmountStr = fields.getAssetDetails().getDamageAmount();
            try {
                double damageAmount = Double.parseDouble(damageAmountStr != null ? damageAmountStr : "0");
                if (damageAmount < 25000) {
                    route = "Fast-track";
                }
            } catch (NumberFormatException e) {
                // Continue with default route
            }
        }

        return route;
    }

    /**
     * Detect fraud indicators
     */
    public List<String> detectFlags(ExtractedFields fields, String documentContent) {
        List<String> flags = new ArrayList<>();

        // Check description for fraud keywords
        if (fields.getIncidentInfo() != null && fields.getIncidentInfo().getDescription() != null) {
            String description = fields.getIncidentInfo().getDescription().toLowerCase();
            for (String keyword : FRAUD_KEYWORDS) {
                if (description.contains(keyword)) {
                    flags.add("Investigation Flag - Keyword: " + keyword);
                }
            }
        }

        // Check full document content for fraud keywords
        String lowerContent = documentContent.toLowerCase();
        for (String keyword : FRAUD_KEYWORDS) {
            if (lowerContent.contains(keyword)) {
                flags.add("Investigation Flag - Keyword: " + keyword);
            }
        }

        return flags.stream().distinct().toList();
    }

    /**
     * Generate reasoning for routing decision
     */
    public String generateReasoning(ExtractedFields fields, List<String> missingFields, String route, List<String> flags) {
        StringBuilder reasoning = new StringBuilder();

        // Check missing fields
        if (!missingFields.isEmpty()) {
            reasoning.append("Mandatory fields missing: ").append(String.join(", ", missingFields)).append(". ");
        }

        // Check claim type
        String claimType = fields.getClaimType();
        if (claimType != null && claimType.toLowerCase().contains("injury")) {
            reasoning.append("Claim is for injury type requiring specialist review. ");
        }

        // Check damage amount
        if (fields.getAssetDetails() != null) {
            String damageAmountStr = fields.getAssetDetails().getDamageAmount();
            try {
                double damageAmount = Double.parseDouble(damageAmountStr != null ? damageAmountStr : "0");
                if (damageAmount < 25000) {
                    reasoning.append("Estimated damage (£").append(String.format("%.2f", damageAmount))
                            .append(") is below £25,000 threshold - eligible for fast-track processing. ");
                } else {
                    reasoning.append("Estimated damage (£").append(String.format("%.2f", damageAmount))
                            .append(") exceeds £25,000 threshold - requires comprehensive review. ");
                }
            } catch (NumberFormatException e) {
                reasoning.append("Damage amount could not be parsed. ");
            }
        }

        // Check flags
        if (!flags.isEmpty()) {
            reasoning.append("Fraud indicators detected: ").append(String.join(", ", flags)).append(". ");
        }

        if (reasoning.length() == 0) {
            reasoning.append("Claim meets all basic requirements and appears complete. Routing to standard processing.");
        }

        return reasoning.toString().trim();
    }

    // ==================== Field Extraction Methods ====================

    private PolicyInfo extractPolicyInfo(String content) {
        PolicyInfo policy = new PolicyInfo();
        
        // Extract policy number
        String policyNumber = extractValue(content, 
            "(?i)policy\\s*(?:number|no\\.?|#)?[:\\s]*([A-Z0-9-]+)");
        policy.setPolicyNumber(policyNumber);

        // Extract policyholder name
        String policyholderName = extractValue(content,
            "(?i)(?:policyholder|insured|policy\\s*holder)\\s*(?:name)?[:\\s]*([A-Za-z\\s]+?)(?:\\n|\\.|,|$)");
        policy.setPolicyholderName(policyholderName);

        // Extract effective dates
        String dateRange = extractValue(content,
            "(?i)effective\\s*(?:date)?[:\\s]*([\\d/\\-]+)\\s*(?:to|through|-|through)\\s*([\\d/\\-]+)");
        if (!dateRange.isEmpty()) {
            String[] dates = dateRange.split("\\|");
            if (dates.length == 2) {
                policy.setEffectiveDateStart(dates[0].trim());
                policy.setEffectiveDateEnd(dates[1].trim());
            }
        }

        return policy;
    }

    private IncidentInfo extractIncidentInfo(String content) {
        IncidentInfo incident = new IncidentInfo();

        // Extract date
        String date = extractValue(content,
            "(?i)(?:date\\s*of|incident\\s*date|loss\\s*date|date)[:\\s]*([\\d/\\-]+)");
        incident.setDate(date);

        // Extract time
        String time = extractValue(content,
            "(?i)(?:time|incident\\s*time)[:\\s]*([\\d:]+\\s*(?:am|pm)?)");
        incident.setTime(time);

        // Extract location
        String location = extractValue(content,
            "(?i)(?:location|place|address|where)[:\\s]*([^\\n]+?)(?:\\n|,|$)");
        incident.setLocation(location);

        // Extract description - get a larger text block
        String description = extractValue(content,
            "(?i)(?:description|incident|what\\s*happened|details)[:\\s]*([^\\n]+(?:\\n[^\\n]+){0,3})");
        incident.setDescription(description);

        return incident;
    }

    private InvolvedParties extractInvolvedParties(String content) {
        InvolvedParties parties = new InvolvedParties();

        // Extract claimant
        String claimant = extractValue(content,
            "(?i)(?:claimant|policyholder|insured)[:\\s]*([A-Za-z\\s]+?)(?:\\n|,|$)");
        parties.setClaimant(claimant);

        // Extract claimant contact
        String claimantContact = extractValue(content,
            "(?i)(?:claimant\\s*contact|claimant\\s*phone|phone\\s*number)[:\\s]*([\\d\\s\\-\\+()]+)");
        parties.setClaimantContact(claimantContact);

        // Extract third parties
        String thirdPartiesStr = extractValue(content,
            "(?i)(?:third\\s*part(?:y|ies)|other\\s*part(?:y|ies))[:\\s]*([^\\n]+)");
        if (!thirdPartiesStr.isEmpty()) {
            parties.setThirdParties(Arrays.asList(thirdPartiesStr.split(",")));
        }

        return parties;
    }

    private AssetDetails extractAssetDetails(String content) {
        AssetDetails asset = new AssetDetails();

        // Extract asset type
        String assetType = extractValue(content,
            "(?i)(?:asset|item|vehicle|property)\\s*(?:type)[:\\s]*([A-Za-z\\s]+?)(?:\\n|,|$)");
        asset.setAssetType(assetType);

        // Extract asset ID
        String assetId = extractValue(content,
            "(?i)(?:asset\\s*id|vehicle\\s*(?:id|registration|vin)|property\\s*id)[:\\s]*([A-Z0-9-]+)");
        asset.setAssetId(assetId);

        // Extract estimated damage
        String estimatedDamage = extractValue(content,
            "(?i)(?:estimated\\s*(?:damage|cost|loss|value|amount))[:\\s]*[£$€]?\\s*([\\d,]+\\.?\\d*)");
        asset.setEstimatedDamage(estimatedDamage);

        // Extract numeric damage for routing
        if (!estimatedDamage.isEmpty()) {
            try {
                double damageAmount = Double.parseDouble(estimatedDamage.replaceAll(",", ""));
                asset.setDamageAmount(String.valueOf(damageAmount));
            } catch (NumberFormatException e) {
                asset.setDamageAmount("0");
            }
        }

        return asset;
    }

    private String extractClaimType(String content) {
        String claimType = extractValue(content,
            "(?i)(?:claim\\s*type|type\\s*of\\s*claim)[:\\s]*([A-Za-z\\s]+?)(?:\\n|,|$)");
        return claimType;
    }

    private String extractAttachments(String content) {
        String attachments = extractValue(content,
            "(?i)(?:attachment|attached|document|file)[s]?[:\\s]*([^\\n]+)");
        return attachments;
    }

    private String extractInitialEstimate(String content) {
        String estimate = extractValue(content,
            "(?i)(?:initial\\s*estimate|preliminary\\s*estimate|estimated\\s*cost)[:\\s]*[£$€]?\\s*([\\d,]+\\.?\\d*)");
        return estimate;
    }

    // ==================== Helper Methods ====================

    private String extractValue(String content, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(content);

        if (matcher.find()) {
            // If there are capture groups, return the first group
            if (matcher.groupCount() > 0) {
                String value = matcher.group(1);
                // If there are multiple groups, join them
                if (matcher.groupCount() > 1) {
                    StringBuilder result = new StringBuilder(value);
                    for (int i = 2; i <= matcher.groupCount(); i++) {
                        String groupValue = matcher.group(i);
                        if (groupValue != null && !groupValue.isEmpty()) {
                            result.append("|").append(groupValue);
                        }
                    }
                    return result.toString().trim();
                }
                return value != null ? value.trim() : "";
            }
        }
        return "";
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
