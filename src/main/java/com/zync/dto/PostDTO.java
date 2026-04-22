package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PostDTO {
    private Long id;
    private UserDTO user;
    private String content;
    private String postType;
    private String imageUrl;
    private Integer likes;
    private Long commentCount;
    private Boolean likedByMe;
    private LocalDateTime createdAt;
}
