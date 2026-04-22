package com.zync.common.api;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;

@Value
@Builder
public class ApiError {
    String code;
    String message;
    int status;
    String path;
    String correlationId;
    LocalDateTime timestamp;
    List<FieldViolation> fields;

    @Value
    @Builder
    public static class FieldViolation {
        String field;
        String message;
    }
}
