package com.zync.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRegistrationFormDTO {
    private Long id;
    private Long eventId;
    private Integer version;
    private String status;
    private List<EventFormFieldDTO> fields;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
