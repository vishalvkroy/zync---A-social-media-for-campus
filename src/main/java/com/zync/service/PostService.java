package com.zync.service;

import com.zync.dto.*;
import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public Page<PostDTO> getFeed(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toDTO);
    }

    public PostDTO createPost(CreatePostRequest req, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Post post = Post.builder()
                .user(user)
                .content(req.getContent())
                .postType(req.getPostType() != null ? req.getPostType() : "GENERAL")
                .imageUrl(req.getImageUrl())
                .build();
        return toDTO(postRepository.save(post));
    }

    @Transactional
    public PostDTO likePost(Long postId, String email) {
        Post post = postRepository.findById(postId).orElseThrow();
        post.setLikes(post.getLikes() + 1);
        return toDTO(postRepository.save(post));
    }

    public CommentDTO addComment(Long postId, CreateCommentRequest req, String email) {
        Post post = postRepository.findById(postId).orElseThrow();
        User user = userRepository.findByEmail(email).orElseThrow();
        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(req.getContent())
                .build();
        comment = commentRepository.save(comment);
        return CommentDTO.builder()
                .id(comment.getId())
                .user(AuthService.toDTO(user))
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public List<CommentDTO> getComments(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow();
        return commentRepository.findByPostOrderByCreatedAtAsc(post).stream()
                .map(c -> CommentDTO.builder()
                        .id(c.getId())
                        .user(AuthService.toDTO(c.getUser()))
                        .content(c.getContent())
                        .createdAt(c.getCreatedAt())
                        .build())
                .toList();
    }

    public void deletePost(Long postId, String email) {
        Post post = postRepository.findById(postId).orElseThrow();
        if (!post.getUser().getEmail().equals(email)) {
            throw new SecurityException("Not your post");
        }
        postRepository.delete(post);
    }

    private PostDTO toDTO(Post p) {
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
