package com.zync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class EventFormFieldRequest {

    @NotBlank
    private String key;

    @NotBlank
    private String label;

    @NotBlank
    @Pattern(regexp = "TEXT|TEXTAREA|SELECT|FILE", message = "Field type must be TEXT, TEXTAREA, SELECT, or FILE")
    private String type;

    private boolean required;
    private String optionsJson;
    private Integer maxLength;
    private String fileRulesJson;
}
