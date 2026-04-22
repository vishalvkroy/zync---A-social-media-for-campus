package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HackathonRequestDTO {
    private Long id;
    private UserDTO owner;
    private String title;
    private String description;
    private String hackathonName;
    private String requiredSkills;
    private String duration;
    private Integer slotsAvailable;
    private String status;
    private LocalDateTime createdAt;
}
