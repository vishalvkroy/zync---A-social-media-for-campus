package com.zync.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventApplicationDTO {
    private Long id;
    private Long eventId;
    private UserDTO applicant;
    private String status;
    private String decisionNote;
    private UserDTO reviewer;
    private Map<String, String> answers;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
}
