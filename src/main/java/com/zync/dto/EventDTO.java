package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EventDTO {
    private Long id;
    private UserDTO creator;
    private String title;
    private String description;
    private String eventType;
    private String location;
    private LocalDateTime eventDate;
    private String registrationMode;
    private Integer rsvpCount;
    private LocalDateTime createdAt;
}
