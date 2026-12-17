package com.phoducvong.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.phoducvong.common.exception.ErrorCode;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        Instant timestamp,
        String traceId
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getDefaultMessage(), data, Instant.now(), null);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, ErrorCode.SUCCESS.getCode(), message, data, Instant.now(), null);
    }

    public static ApiResponse<Void> okMessage(String message) {
        return new ApiResponse<>(true, ErrorCode.SUCCESS.getCode(), message, null, Instant.now(), null);
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getDefaultMessage(), null, Instant.now(), null);
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, errorCode.getCode(), message, null, Instant.now(), null);
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode, String message, T details) {
        return new ApiResponse<>(false, errorCode.getCode(), message, details, Instant.now(), null);
    }

    public static <T> ApiResponse<T> error(String code, String message, String traceId) {
        return new ApiResponse<>(false, code, message, null, Instant.now(), traceId);
    }
}
