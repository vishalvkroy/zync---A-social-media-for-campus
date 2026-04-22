package com.zync.api.websocket;

import com.zync.dto.ChatMessage;
import com.zync.dto.SendMessageRequest;
import com.zync.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageService messageService;

    /**
     * Handles incoming chat messages via WebSocket.
     * Client sends to /app/chat, server routes to /user/{receiverId}/queue/messages
     */
    @MessageMapping("/chat")
    public void handleChat(ChatMessage message, Principal principal) {
        message.setSenderName(principal.getName());
        message.setTimestamp(LocalDateTime.now());
        message.setType("CHAT");

        // Persist to DB
        SendMessageRequest req = new SendMessageRequest();
        req.setReceiverId(message.getReceiverId());
        req.setContent(message.getContent());
        messageService.sendMessage(req, principal.getName());

        // Deliver to receiver
        messagingTemplate.convertAndSendToUser(
                String.valueOf(message.getReceiverId()),
                "/queue/messages",
                message
        );

        // Echo back to sender
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/messages",
                message
        );
    }

    /**
     * Broadcast a notification to a specific user
     */
    public void sendNotification(Long userId, String notificationMessage) {
        ChatMessage notification = ChatMessage.builder()
                .type("NOTIFICATION")
                .content(notificationMessage)
                .timestamp(LocalDateTime.now())
                .build();
        messagingTemplate.convertAndSendToUser(
                String.valueOf(userId),
                "/queue/notifications",
                notification
        );
    }
}
