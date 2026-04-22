package com.zync.api.v1;

import com.zync.dto.*;
import com.zync.service.MessagingV2Service;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessagingV1Controller {

    private final MessagingV2Service messagingV2Service;

    @PostMapping("/conversations")
    public ResponseEntity<ConversationSummaryDTO> startConversation(
            @Valid @RequestBody StartConversationRequest req,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(messagingV2Service.startDm(req, user.getUsername()));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDTO>> listConversations(
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(messagingV2Service.getConversations(user.getUsername()));
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<List<MessageDTO>> messages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(messagingV2Service.getMessages(conversationId, user.getUsername()));
    }

    @PostMapping
    public ResponseEntity<MessageDTO> send(
            @Valid @RequestBody SendConversationMessageRequest req,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(messagingV2Service.sendMessage(req, user.getUsername()));
    }

    @PostMapping("/conversations/{conversationId}/seen")
    public ResponseEntity<Void> seen(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails user
    ) {
        messagingV2Service.markSeen(conversationId, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
