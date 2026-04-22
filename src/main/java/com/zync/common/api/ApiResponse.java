package com.zync.common.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * Standard API Response Wrapper
 * 
 * BENEFITS:
 * ✅ Consistent response format
 * ✅ Easy error handling
 * ✅ Metadata (pagination, timestamps)
 * ✅ Client knows what to expect
 * 
 * USAGE:
 * 
 * Success:
 * {
 *   "success": true,
 *   "code": 200,
 *   "message": "Posts fetched successfully",
 *   "data": { page: [...], total: 100 },
 *   "timestamp": "2026-04-22T15:30:00"
 * }
 * 
 * Error:
 * {
 *   "success": false,
 *   "code": 400,
 *   "message": "Validation failed",
 *   "errors": { "email": "must be valid email" },
 *   "timestamp": "2026-04-22T15:30:00"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private boolean success;
    private int code;
    private String message;
    private T data;
    private java.util.Map<String, String> errors;
    private LocalDateTime timestamp;
    
    /**
     * Success response with data
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .code(200)
            .message(message != null ? message : "Success")
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Success response with custom code
     */
    public static <T> ApiResponse<T> success(int code, T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .code(code)
            .message(message)
            .data(data)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Error response
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .code(code)
            .message(message)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Validation error response
     */
    public static <T> ApiResponse<T> validationError(java.util.Map<String, String> errors) {
        return ApiResponse.<T>builder()
            .success(false)
            .code(422)
            .message("Validation failed")
            .errors(errors)
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Not found response
     */
    public static <T> ApiResponse<T> notFound(String resource) {
        return ApiResponse.<T>builder()
            .success(false)
            .code(404)
            .message(resource + " not found")
            .timestamp(LocalDateTime.now())
            .build();
    }
    
    /**
     * Unauthorized response
     */
    public static <T> ApiResponse<T> unauthorized() {
        return ApiResponse.<T>builder()
            .success(false)
            .code(401)
            .message("Unauthorized - please login")
            .timestamp(LocalDateTime.now())
            .build();
    }
}
