package com.zync.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {
    private Long userId;
    private String name;
    private String branch;
    private Integer year;
    private String bio;
    private String headline;
    private Integer reputation;
    private Integer profileCompleteness;
    private String profileVisibility;
    private Boolean discoverable;
    private String messagePermission;
    private String avatarUrl;
    private String bannerUrl;
    private List<String> skills;
    private String githubUrl;
    private String linkedinUrl;
}
