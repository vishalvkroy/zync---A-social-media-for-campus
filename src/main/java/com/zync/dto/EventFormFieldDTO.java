package com.zync.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventFormFieldDTO {
    private Long id;
    private String key;
    private String label;
    private String type;
    private Boolean required;
    private String optionsJson;
    private Integer maxLength;
    private String fileRulesJson;
    private Integer orderIndex;
}
