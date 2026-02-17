package com.ams.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Generic API response wrapper matching the frontend's expected shape:
 * {@code { "data": ..., "message": "OK", "total": N }}
 *
 * @param <T> the type of the response data
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        T data,
        String message,
        Long total
) {
    public ApiResponse(T data, String message) {
        this(data, message, null);
    }
}
