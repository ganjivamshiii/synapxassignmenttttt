package com.example.synapxassignment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssetDetails {
    private String assetType;
    private String assetId;
    private String estimatedDamage;
    private String damageAmount; // numeric value for routing decisions
}
