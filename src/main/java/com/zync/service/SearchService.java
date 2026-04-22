package com.zync.service;

import com.zync.dto.*;
import com.zync.model.Event;
import com.zync.model.Post;
import com.zync.model.User;
import com.zync.repository.CommentRepository;
import com.zync.repository.EventRepository;
import com.zync.repository.PostRepository;
import com.zync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public GlobalSearchResponse search(String q, List<String> types, int page, int size) {
        int offset = Math.max(0, page) * Math.max(1, size);
        int limit = Math.max(1, size);

        boolean usersRequested = types.isEmpty() || types.contains("users");
        boolean eventsRequested = types.isEmpty() || types.contains("events");
        boolean postsRequested = types.isEmpty() || types.contains("posts");

        List<UserDTO> users = usersRequested
                ? userRepository.searchUsersFullText(q, PageRequest.of(page, size))
                        .getContent().stream().map(AuthService::toDTO).toList()
                : List.of();

        List<EventDTO> events = eventsRequested
                ? eventRepository.searchEventsFullText(q, PageRequest.of(page, size))
                        .getContent().stream().map(this::toEventDTO).toList()
                : List.of();

        List<PostDTO> posts = postsRequested
                ? postRepository.searchPostsFullText(q, PageRequest.of(page, size))
                        .getContent().stream().map(this::toPostDTO).toList()
                : List.of();

        return GlobalSearchResponse.builder()
                .users(users)
                .events(events)
                .posts(posts)
                .userCount(users.size())
                .eventCount(events.size())
                .postCount(posts.size())
                .build();
    }

    public GlobalSearchResponse globalSearch(String q) {
        return search(q, List.of(), 0, 20);
    }

    private EventDTO toEventDTO(Event e) {
        return EventDTO.builder()
                .id(e.getId())
                .creator(AuthService.toDTO(e.getCreator()))
                .title(e.getTitle())
                .description(e.getDescription())
                .eventType(e.getEventType())
                .location(e.getLocation())
                .eventDate(e.getEventDate())
                .registrationMode(e.getRegistrationMode())
                .rsvpCount(e.getRsvpCount())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private PostDTO toPostDTO(Post p) {
        return PostDTO.builder()
                .id(p.getId())
                .user(AuthService.toDTO(p.getUser()))
                .content(p.getContent())
                .postType(p.getPostType())
                .imageUrl(p.getImageUrl())
                .likes(p.getLikes())
                .commentCount(commentRepository.countByPost(p))
                .createdAt(p.getCreatedAt())
                .build();
    }
}
