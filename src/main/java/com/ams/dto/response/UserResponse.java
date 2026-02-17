package com.ams.dto.response;

import com.ams.entity.Role;

import java.time.Instant;

/**
 * DTO for returning user information in API responses.
 * Excludes sensitive fields like password.
 */
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        Instant createdAt
) {
}
