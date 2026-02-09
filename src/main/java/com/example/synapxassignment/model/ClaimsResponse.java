package com.example.synapxassignment.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimsResponse {
    @JsonProperty("extractedFields")
    private ExtractedFields extractedFields;
    
    @JsonProperty("missingFields")
    private List<String> missingFields;
    
    @JsonProperty("recommendedRoute")
    private String recommendedRoute;
    
    @JsonProperty("reasoning")
    private String reasoning;
    
    @JsonProperty("flags")
    private List<String> flags;
}
