package com.zync.service;

import com.zync.dto.FollowRequestDTO;
import com.zync.dto.UserDTO;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SocialService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final FollowRepository followRepository;
    private final FollowRequestRepository followRequestRepository;
    private final BlockedUserRepository blockedUserRepository;

    @Transactional
    public String followUser(Long targetUserId, String actorEmail) {
        User actor = userRepository.findByEmail(actorEmail).orElseThrow();
        User target = userRepository.findById(targetUserId).orElseThrow();

        if (Objects.equals(actor.getId(), target.getId())) {
            throw new IllegalArgumentException("You cannot follow yourself");
        }
        if (blockedUserRepository.existsByBlockerIdAndBlockedId(target.getId(), actor.getId())) {
            throw new SecurityException("You are blocked by this user");
        }

        Profile targetProfile = profileRepository.findByUserId(target.getId())
                .orElseGet(() -> profileRepository.save(Profile.builder().user(target).build()));

        if ("FOLLOWERS_ONLY".equalsIgnoreCase(targetProfile.getProfileVisibility())) {
            FollowRequest req = followRequestRepository.findByRequesterIdAndTargetId(actor.getId(), target.getId())
                    .orElse(FollowRequest.builder()
                            .requester(actor)
                            .target(target)
                            .createdAt(LocalDateTime.now())
                            .build());
            req.setStatus("PENDING");
            req.setReviewedAt(null);
            followRequestRepository.save(req);
            return "REQUESTED";
        }

        if (!followRepository.existsByFollowerIdAndFollowingId(actor.getId(), target.getId())) {
            followRepository.save(Follow.builder().follower(actor).following(target).build());
        }
        return "FOLLOWING";
    }

    @Transactional
    public void unfollowUser(Long targetUserId, String actorEmail) {
        User actor = userRepository.findByEmail(actorEmail).orElseThrow();
        followRepository.findByFollowerIdAndFollowingId(actor.getId(), targetUserId)
                .ifPresent(followRepository::delete);
    }

    @Transactional
    public FollowRequestDTO reviewFollowRequest(Long requesterId, String action, String actorEmail) {
        User actor = userRepository.findByEmail(actorEmail).orElseThrow();
        FollowRequest request = followRequestRepository.findByRequesterIdAndTargetId(requesterId, actor.getId())
                .orElseThrow(() -> new NoSuchElementException("Follow request not found"));

        String normalized = action.trim().toLowerCase();
        if (!normalized.equals("accept") && !normalized.equals("reject")) {
            throw new IllegalArgumentException("Action must be accept or reject");
        }

        request.setStatus(normalized.equals("accept") ? "ACCEPTED" : "REJECTED");
        request.setReviewedAt(LocalDateTime.now());
        request = followRequestRepository.save(request);

        if ("ACCEPTED".equals(request.getStatus()) &&
                !followRepository.existsByFollowerIdAndFollowingId(request.getRequester().getId(), actor.getId())) {
            followRepository.save(Follow.builder().follower(request.getRequester()).following(actor).build());
        }

        return FollowRequestDTO.builder()
                .id(request.getId())
                .requester(AuthService.toDTO(request.getRequester()))
                .target(AuthService.toDTO(request.getTarget()))
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .reviewedAt(request.getReviewedAt())
                .build();
    }

    public List<UserDTO> getMutuals(Long targetUserId, String actorEmail) {
        User actor = userRepository.findByEmail(actorEmail).orElseThrow();
        Set<Long> mine = new HashSet<>(followRepository.findFollowingIds(actor.getId()));
        Set<Long> theirs = new HashSet<>(followRepository.findFollowingIds(targetUserId));
        mine.retainAll(theirs);
        if (mine.isEmpty()) {
            return List.of();
        }
        return userRepository.findAllById(mine).stream().map(AuthService::toDTO).toList();
    }

    public List<FollowRequestDTO> getPendingRequests(String actorEmail) {
        User actor = userRepository.findByEmail(actorEmail).orElseThrow();
        return followRequestRepository.findByTargetIdAndStatusOrderByCreatedAtDesc(actor.getId(), "PENDING")
                .stream()
                .map(req -> FollowRequestDTO.builder()
                        .id(req.getId())
                        .requester(AuthService.toDTO(req.getRequester()))
                        .target(AuthService.toDTO(req.getTarget()))
                        .status(req.getStatus())
                        .createdAt(req.getCreatedAt())
                        .reviewedAt(req.getReviewedAt())
                        .build())
                .toList();
    }
}
