package com.example.synapxassignment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncidentInfo {
    private String date;
    private String time;
    private String location;
    private String description;
}
