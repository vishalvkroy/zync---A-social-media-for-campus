package com.zync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SendConversationMessageRequest {

    @NotNull
    private Long conversationId;

    @NotBlank
    private String content;

    private String messageType;
    private String metadataJson;
}
