package com.zync.repository;

import com.zync.model.ConversationMember;
import com.zync.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {

    List<ConversationMember> findByUserId(Long userId);

    Optional<ConversationMember> findByConversationIdAndUserId(Long conversationId, Long userId);

    @Query("SELECT cm.conversation.id FROM ConversationMember cm WHERE cm.user.id = :userId")
    List<Long> findConversationIdsByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT cm.user FROM ConversationMember cm
        WHERE cm.conversation.id = :conversationId AND cm.user.id <> :excludeUserId
    """)
    Optional<User> findPartner(@Param("conversationId") Long conversationId,
                               @Param("excludeUserId") Long excludeUserId);

    @Query("""
        SELECT COUNT(m) FROM Message m
        WHERE m.conversation.id = :conversationId
        AND m.createdAt > :after
        AND m.sender.id <> :viewerId
    """)
    long countUnread(@Param("conversationId") Long conversationId,
                     @Param("after") LocalDateTime after,
                     @Param("viewerId") Long viewerId);
}

