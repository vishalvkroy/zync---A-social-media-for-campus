package com.zync.dto;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizedFeedDTO {
    private List<PostDTO> posts;
    private List<EventDTO> relevantEvents;
}
