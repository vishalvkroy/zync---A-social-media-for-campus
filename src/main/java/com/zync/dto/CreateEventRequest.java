package com.zync.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateEventRequest {
    @NotBlank
    private String title;

    private String description;
    private String eventType;
    private String location;

    @NotNull
    @Future
    private LocalDateTime eventDate;

    @Pattern(regexp = "JOIN|APPLY", message = "Registration mode must be JOIN or APPLY")
    private String registrationMode;
}
