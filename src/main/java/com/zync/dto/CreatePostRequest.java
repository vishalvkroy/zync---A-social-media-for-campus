package com.zync.dto;

import lombok.Data;

@Data
public class CreatePostRequest {
    private String content;
    private String postType;
    private String imageUrl;
}
