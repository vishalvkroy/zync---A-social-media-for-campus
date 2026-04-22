package com.zync.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UploadProfileMediaRequest {

    @NotBlank
    private String mediaType;

    @NotBlank
    private String originalUrl;

    private String transformedUrl;
    private String thumbnailUrl;

    @NotBlank
    private String mimeType;

    @NotNull
    private Long sizeBytes;
}
