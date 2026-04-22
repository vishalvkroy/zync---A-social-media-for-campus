package com.zync.service;

import com.zync.dto.*;
import com.zync.model.Event;
import com.zync.model.Post;
import com.zync.model.User;
import com.zync.repository.CommentRepository;
import com.zync.repository.EventRepository;
import com.zync.repository.FollowRepository;
import com.zync.repository.PostRepository;
import com.zync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalizedFeedService {

    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final PostRepository postRepository;
    private final EventRepository eventRepository;
    private final CommentRepository commentRepository;

    public PersonalizedFeedDTO getFeed(String email, int page, int size) {
        User me = userRepository.findByEmail(email).orElseThrow();
        List<Long> following = new ArrayList<>(followRepository.findFollowingIds(me.getId()));
        if (!following.contains(me.getId())) {
            following.add(me.getId());
        }

        List<Post> posts = postRepository.findByUserIdInOrderByCreatedAtDesc(following, PageRequest.of(page, size)).getContent();

        List<Event> events;
        if (me.getBranch() != null && !me.getBranch().isBlank()) {
            events = eventRepository.findRelevantByBranch(me.getBranch(), PageRequest.of(0, Math.min(size, 20))).getContent();
        } else {
            events = eventRepository.findByOrderByEventDateAsc(PageRequest.of(0, Math.min(size, 20))).getContent();
        }

        return PersonalizedFeedDTO.builder()
                .posts(posts.stream().map(this::toPostDTO).toList())
                .relevantEvents(events.stream().map(this::toEventDTO).toList())
                .build();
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
