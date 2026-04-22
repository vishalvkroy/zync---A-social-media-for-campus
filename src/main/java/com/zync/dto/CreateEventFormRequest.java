package com.zync.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateEventFormRequest {

    @Valid
    @NotEmpty
    private List<EventFormFieldRequest> fields;
}
