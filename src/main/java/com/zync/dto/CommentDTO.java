package com.zync.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CommentDTO {
    private Long id;
    private UserDTO user;
    private String content;
    private LocalDateTime createdAt;
}
