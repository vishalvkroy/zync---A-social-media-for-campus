package com.zync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EventFieldAnswerRequest {

    @NotBlank
    private String fieldKey;

    private String value;
}
