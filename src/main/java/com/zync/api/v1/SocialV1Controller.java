package com.zync.api.v1;

import com.zync.dto.FollowRequestDTO;
import com.zync.dto.UserDTO;
import com.zync.service.SocialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class SocialV1Controller {

    private final SocialService socialService;

    @PostMapping("/{id}/follow")
    public ResponseEntity<Map<String, String>> follow(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user
    ) {
        String state = socialService.followUser(id, user.getUsername());
        return ResponseEntity.ok(Map.of("status", state));
    }

    @DeleteMapping("/{id}/follow")
    public ResponseEntity<Void> unfollow(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user
    ) {
        socialService.unfollowUser(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/follow-request/{action}")
    public ResponseEntity<FollowRequestDTO> reviewRequest(
            @PathVariable Long id,
            @PathVariable String action,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(socialService.reviewFollowRequest(id, action, user.getUsername()));
    }

    @GetMapping("/follow-requests")
    public ResponseEntity<List<FollowRequestDTO>> pendingRequests(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(socialService.getPendingRequests(user.getUsername()));
    }

    @GetMapping("/{id}/mutuals")
    public ResponseEntity<List<UserDTO>> mutuals(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user
    ) {
        return ResponseEntity.ok(socialService.getMutuals(id, user.getUsername()));
    }
}
