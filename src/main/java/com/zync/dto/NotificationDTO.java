package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private String type;
    private String message;
    private Boolean isRead;
    private Long refId;
    private LocalDateTime createdAt;
}
