package com.example.synapxassignment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExtractedFields {
    private PolicyInfo policyInfo;
    private IncidentInfo incidentInfo;
    private InvolvedParties involvedParties;
    private AssetDetails assetDetails;
    private String claimType;
    private String attachments;
    private String initialEstimate;
}
