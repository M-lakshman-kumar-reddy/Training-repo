package com.training.customer.dto;

import java.util.Map;

public record ApiResponse<T>(boolean success, int status, String message, T data, Map<String, String> errors) {
    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(true, status, message, data, Map.of());
    }

    public static ApiResponse<Void> failure(int status, String message, Map<String, String> errors) {
        return new ApiResponse<>(false, status, message, null, errors);
    }
}
