package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String branch;
    private Integer year;
    private String bio;
    private String avatarUrl;
    private String githubUrl;
    private String linkedinUrl;
    private String lookingFor;
    private Integer reputation;
    private List<String> skills;
    private LocalDateTime createdAt;
}
