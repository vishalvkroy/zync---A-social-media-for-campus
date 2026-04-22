package com.zync.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class EventApplicationSubmissionRequest {

    @Valid
    @NotEmpty
    private List<EventFieldAnswerRequest> answers;
}
