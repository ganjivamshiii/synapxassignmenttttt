package com.example.synapxassignment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyInfo {
    private String policyNumber;
    private String policyholderName;
    private String effectiveDateStart;
    private String effectiveDateEnd;
}
