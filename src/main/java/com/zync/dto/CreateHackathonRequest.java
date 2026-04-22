package com.zync.dto;

import lombok.Data;

@Data
public class CreateHackathonRequest {
    private String title;
    private String description;
    private String hackathonName;
    private String requiredSkills;
    private String duration;
    private Integer slotsAvailable;
}
