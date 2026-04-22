package com.zync.repository;

import com.zync.model.FollowRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowRequestRepository extends JpaRepository<FollowRequest, Long> {
    Optional<FollowRequest> findByRequesterIdAndTargetId(Long requesterId, Long targetId);
    List<FollowRequest> findByTargetIdAndStatusOrderByCreatedAtDesc(Long targetId, String status);
}
