package com.zync.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationSummaryDTO {
    private Long conversationId;
    private String type;
    private UserDTO partner;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;
}
