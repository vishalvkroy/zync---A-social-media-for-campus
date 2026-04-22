package com.zync.service;

import com.zync.dto.*;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessagingV2Service {

    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository memberRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public ConversationSummaryDTO startDm(StartConversationRequest req, String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        User partner = userRepository.findById(req.getUserId()).orElseThrow();
        if (me.getId().equals(partner.getId()))
            throw new IllegalArgumentException("Cannot start a conversation with yourself");

        Conversation conv = conversationRepository.findDmByUsers(me.getId(), partner.getId())
                .orElseGet(() -> {
                    Conversation c = conversationRepository.save(
                            Conversation.builder().type("DM").updatedAt(LocalDateTime.now()).build());
                    memberRepository.save(ConversationMember.builder().conversation(c).user(me).build());
                    memberRepository.save(ConversationMember.builder().conversation(c).user(partner).build());
                    return c;
                });

        return toSummary(conv, me.getId());
    }

    public List<ConversationSummaryDTO> getConversations(String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        return conversationRepository.findByMemberOrderedByUpdatedAt(me.getId())
                .stream()
                .map(c -> toSummary(c, me.getId()))
                .toList();
    }

    public List<MessageDTO> getMessages(Long conversationId, String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        memberRepository.findByConversationIdAndUserId(conversationId, me.getId())
                .orElseThrow(() -> new SecurityException("Not a member"));
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream().map(this::toMessageDTO).toList();
    }

    @Transactional
    public MessageDTO sendMessage(SendConversationMessageRequest req, String email) {
        User sender = userRepository.findByEmail(email).orElseThrow();
        Conversation conv = conversationRepository.findById(req.getConversationId()).orElseThrow();
        memberRepository.findByConversationIdAndUserId(conv.getId(), sender.getId())
                .orElseThrow(() -> new SecurityException("Not a member"));

        User receiver = memberRepository.findPartner(conv.getId(), sender.getId()).orElse(sender);

        Message msg = messageRepository.save(Message.builder()
                .conversation(conv)
                .sender(sender)
                .receiver(receiver)
                .content(req.getContent().trim())
                .messageType(req.getMessageType() == null ? "TEXT" : req.getMessageType())
                .metadataJson(req.getMetadataJson())
                .isRead(false)
                .build());

        conv.setLastMessage(msg);
        conv.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conv);
        return toMessageDTO(msg);
    }

    @Transactional
    public void markSeen(Long conversationId, String email) {
        User me = userRepository.findByEmail(email).orElseThrow();
        ConversationMember member = memberRepository.findByConversationIdAndUserId(conversationId, me.getId())
                .orElseThrow(() -> new SecurityException("Not a member"));
        messageRepository.findTopByConversationIdOrderByCreatedAtDesc(conversationId)
                .ifPresent(latest -> {
                    member.setLastReadMessage(latest);
                    memberRepository.save(member);
                });
    }

    private ConversationSummaryDTO toSummary(Conversation conv, Long viewerId) {
        User partner = memberRepository.findPartner(conv.getId(), viewerId).orElse(null);
        Message last = conv.getLastMessage();

        long unread = 0;
        ConversationMember me = memberRepository.findByConversationIdAndUserId(conv.getId(), viewerId).orElse(null);
        if (me != null) {
            LocalDateTime after = me.getLastReadMessage() != null
                    ? me.getLastReadMessage().getCreatedAt()
                    : LocalDateTime.of(2000, 1, 1, 0, 0);
            unread = memberRepository.countUnread(conv.getId(), after, viewerId);
        }

        return ConversationSummaryDTO.builder()
                .conversationId(conv.getId())
                .type(conv.getType())
                .partner(partner != null ? AuthService.toDTO(partner) : null)
                .lastMessage(last != null ? last.getContent() : null)
                .lastMessageAt(last != null ? last.getCreatedAt() : conv.getUpdatedAt())
                .unreadCount(unread)
                .build();
    }

    private MessageDTO toMessageDTO(Message m) {
        return MessageDTO.builder()
                .id(m.getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getName())
                .senderAvatar(m.getSender().getAvatarUrl())
                .receiverId(m.getReceiver() != null ? m.getReceiver().getId() : null)
                .content(m.getContent())
                .isRead(m.getIsRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
