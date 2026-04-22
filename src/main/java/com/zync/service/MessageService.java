package com.zync.service;

import com.zync.dto.*;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageDTO sendMessage(SendMessageRequest req, String senderEmail) {
        User sender = userRepository.findByEmail(senderEmail).orElseThrow();
        User receiver = userRepository.findById(req.getReceiverId()).orElseThrow();

        Message msg = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .content(req.getContent())
                .build();
        msg = messageRepository.save(msg);
        return toDTO(msg);
    }

    public List<MessageDTO> getConversation(Long otherUserId, String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        messageRepository.markMessagesAsRead(otherUserId, me.getId());
        return messageRepository.findConversation(me.getId(), otherUserId)
                .stream().map(this::toDTO).toList();
    }

    public List<UserDTO> getChatPartners(String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        return messageRepository.findChatPartners(me.getId())
                .stream().map(AuthService::toDTO).toList();
    }

    public long getUnreadCount(Long senderId, String receiverEmail) {
        User receiver = userRepository.findByEmail(receiverEmail).orElseThrow();
        return messageRepository.countBySenderIdAndReceiverIdAndIsReadFalse(senderId, receiver.getId());
    }

    private MessageDTO toDTO(Message m) {
        return MessageDTO.builder()
                .id(m.getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getName())
                .senderAvatar(m.getSender().getAvatarUrl())
                .receiverId(m.getReceiver().getId())
                .content(m.getContent())
                .isRead(m.getIsRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
