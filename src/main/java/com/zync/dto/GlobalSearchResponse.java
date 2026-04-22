package com.zync.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSearchResponse {
    private List<UserDTO> users;
    private List<EventDTO> events;
    private List<PostDTO> posts;
    private long userCount;
    private long eventCount;
    private long postCount;
}
