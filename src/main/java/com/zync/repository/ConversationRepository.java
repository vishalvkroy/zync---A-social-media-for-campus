package com.zync.repository;

import com.zync.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("""
        SELECT c FROM Conversation c
        WHERE c.type = 'DM'
        AND EXISTS (SELECT 1 FROM ConversationMember cm WHERE cm.conversation = c AND cm.user.id = :uid1)
        AND EXISTS (SELECT 1 FROM ConversationMember cm WHERE cm.conversation = c AND cm.user.id = :uid2)
    """)
    Optional<Conversation> findDmByUsers(@Param("uid1") Long uid1, @Param("uid2") Long uid2);

    @Query("""
        SELECT c FROM Conversation c
        WHERE EXISTS (SELECT 1 FROM ConversationMember cm WHERE cm.conversation = c AND cm.user.id = :userId)
        ORDER BY c.updatedAt DESC
    """)
    List<Conversation> findByMemberOrderedByUpdatedAt(@Param("userId") Long userId);
}
