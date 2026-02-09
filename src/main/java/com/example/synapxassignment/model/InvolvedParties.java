package com.example.synapxassignment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvolvedParties {
    private String claimant;
    private String claimantContact;
    private List<String> thirdParties;
    private String thirdPartyContact;
}
