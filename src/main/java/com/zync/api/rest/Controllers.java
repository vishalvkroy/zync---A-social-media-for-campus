package com.zync.api.rest;

import com.zync.dto.*;
import jakarta.validation.Valid;
import com.zync.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ─── Auth Controller ──────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}

// ─── User Controller ──────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(userService.getMyProfile(user.getUsername()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateProfile(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody UserDTO updates) {
        return ResponseEntity.ok(userService.updateProfile(user.getUsername(), updates));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getProfile(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> search(@RequestParam String q) {
        return ResponseEntity.ok(userService.searchUsers(q));
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<UserDTO>> leaderboard() {
        return ResponseEntity.ok(userService.getLeaderboard());
    }
}

// ─── Post Controller ──────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
class PostController {

    private final PostService postService;

    @GetMapping
    public ResponseEntity<Page<PostDTO>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(postService.getFeed(page, size));
    }

    @PostMapping
    public ResponseEntity<PostDTO> createPost(
            @RequestBody CreatePostRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(postService.createPost(req, user.getUsername()));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<PostDTO> likePost(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(postService.likePost(id, user.getUsername()));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentDTO>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getComments(id));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable Long id,
            @RequestBody CreateCommentRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(postService.addComment(id, req, user.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        postService.deletePost(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}

// ─── Message Controller ───────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
class MessageController {

    private final MessageService messageService;

    @GetMapping("/partners")
    public ResponseEntity<List<UserDTO>> partners(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messageService.getChatPartners(user.getUsername()));
    }

    @GetMapping("/conversation/{userId}")
    public ResponseEntity<List<MessageDTO>> conversation(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messageService.getConversation(userId, user.getUsername()));
    }

    @PostMapping
    public ResponseEntity<MessageDTO> send(
            @RequestBody SendMessageRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messageService.sendMessage(req, user.getUsername()));
    }
}

// ─── Hackathon Controller ─────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/hackathons")
@RequiredArgsConstructor
class HackathonController {

    private final HackathonService hackathonService;

    @GetMapping
    public ResponseEntity<Page<HackathonRequestDTO>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(hackathonService.getOpenRequests(page, size));
    }

    @PostMapping
    public ResponseEntity<HackathonRequestDTO> create(
            @RequestBody CreateHackathonRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(hackathonService.createRequest(req, user.getUsername()));
    }

    @GetMapping("/search")
    public ResponseEntity<List<HackathonRequestDTO>> search(@RequestParam String skill) {
        return ResponseEntity.ok(hackathonService.findBySkill(skill));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<HackathonRequestDTO> close(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(hackathonService.closeRequest(id, user.getUsername()));
    }
}

// ─── Event Controller ─────────────────────────────────────────────────────────

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<Page<EventDTO>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(eventService.getEvents(page, size));
    }

    @PostMapping
    public ResponseEntity<EventDTO> create(
            @Valid @RequestBody CreateEventRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.createEvent(req, user.getUsername()));
    }

    @PostMapping("/{id}/rsvp")
    public ResponseEntity<EventDTO> rsvp(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.joinEvent(id, user.getUsername()));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<EventDTO> join(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.joinEvent(id, user.getUsername()));
    }

    @PutMapping("/{id}/form")
    public ResponseEntity<EventRegistrationFormDTO> upsertForm(
            @PathVariable Long id,
            @Valid @RequestBody CreateEventFormRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.upsertRegistrationForm(id, req, user.getUsername()));
    }

    @GetMapping("/{id}/form")
    public ResponseEntity<EventRegistrationFormDTO> getForm(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getRegistrationForm(id));
    }

    @PostMapping("/{id}/applications")
    public ResponseEntity<EventApplicationDTO> apply(
            @PathVariable Long id,
            @Valid @RequestBody EventApplicationSubmissionRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.submitApplication(id, req, user.getUsername()));
    }

    @GetMapping("/{id}/applications")
    public ResponseEntity<Page<EventApplicationDTO>> listApplications(
            @PathVariable Long id,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.getApplicationsForOrganizer(id, status, page, size, user.getUsername()));
    }

    @PatchMapping("/{id}/applications/{applicationId}")
    public ResponseEntity<EventApplicationDTO> reviewApplication(
            @PathVariable Long id,
            @PathVariable Long applicationId,
            @Valid @RequestBody EventApplicationReviewRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(eventService.reviewApplication(id, applicationId, req, user.getUsername()));
    }
}

// ─── Messaging V2 Controller ──────────────────────────────────────────────────

@RestController("messagingV2RestController")
@RequestMapping("/api/v2/messages")
@RequiredArgsConstructor
class MessagingV2Controller {

    private final MessagingV2Service messagingV2Service;

    @PostMapping("/conversations")
    public ResponseEntity<ConversationSummaryDTO> startDm(
            @RequestBody StartConversationRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messagingV2Service.startDm(req, user.getUsername()));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDTO>> getConversations(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messagingV2Service.getConversations(user.getUsername()));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(messagingV2Service.getMessages(conversationId, user.getUsername()));
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Long conversationId,
            @RequestBody SendConversationMessageRequest req,
            @AuthenticationPrincipal UserDetails user) {
        req.setConversationId(conversationId);
        return ResponseEntity.ok(messagingV2Service.sendMessage(req, user.getUsername()));
    }

    @PostMapping("/conversations/{conversationId}/seen")
    public ResponseEntity<Void> markSeen(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal UserDetails user) {
        messagingV2Service.markSeen(conversationId, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}

// ─── Social Controller ────────────────────────────────────────────────────────

@RestController("socialRestController")
@RequestMapping("/api/social")
@RequiredArgsConstructor
class SocialController {

    private final SocialService socialService;

    @PostMapping("/follow/{targetUserId}")
    public ResponseEntity<String> follow(
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(socialService.followUser(targetUserId, user.getUsername()));
    }

    @DeleteMapping("/follow/{targetUserId}")
    public ResponseEntity<Void> unfollow(
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetails user) {
        socialService.unfollowUser(targetUserId, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/requests")
    public ResponseEntity<List<FollowRequestDTO>> pendingRequests(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(socialService.getPendingRequests(user.getUsername()));
    }

    @PostMapping("/requests/{requesterId}/{action}")
    public ResponseEntity<FollowRequestDTO> reviewRequest(
            @PathVariable Long requesterId,
            @PathVariable String action,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(socialService.reviewFollowRequest(requesterId, action, user.getUsername()));
    }

    @GetMapping("/mutuals/{targetUserId}")
    public ResponseEntity<List<UserDTO>> mutuals(
            @PathVariable Long targetUserId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(socialService.getMutuals(targetUserId, user.getUsername()));
    }
}

// ─── Profile Controller ───────────────────────────────────────────────────────

@RestController("profileRestController")
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileDTO> getMyProfile(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(profileService.getMyProfile(user.getUsername()));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDTO> updateMyProfile(
            @RequestBody UpdateProfileRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(profileService.updateMyProfile(user.getUsername(), req));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDTO> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PostMapping("/me/media")
    public ResponseEntity<ProfileDTO> addMedia(
            @RequestBody UploadProfileMediaRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(profileService.addProfileMedia(user.getUsername(), req));
    }
}

// ─── Search Controller ────────────────────────────────────────────────────────

@RestController("searchRestController")
@RequestMapping("/api/search")
@RequiredArgsConstructor
class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<GlobalSearchResponse> search(@RequestParam String q) {
        return ResponseEntity.ok(searchService.globalSearch(q));
    }
}

