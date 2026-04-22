package com.zync.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowRequestDTO {
    private Long id;
    private UserDTO requester;
    private UserDTO target;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
