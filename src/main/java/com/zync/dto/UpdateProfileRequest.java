package com.zync.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

@Data
public class UpdateProfileRequest {
    private String bio;
    private String headline;
    private String branch;
    private Integer year;
    private List<String> skills;
    private String githubUrl;
    private String linkedinUrl;

    @Pattern(regexp = "PUBLIC|FOLLOWERS_ONLY", message = "Visibility must be PUBLIC or FOLLOWERS_ONLY")
    private String profileVisibility;

    private Boolean discoverable;

    @Pattern(regexp = "EVERYONE|FOLLOWERS_ONLY|NONE", message = "Message permission must be EVERYONE, FOLLOWERS_ONLY, or NONE")
    private String messagePermission;
}
