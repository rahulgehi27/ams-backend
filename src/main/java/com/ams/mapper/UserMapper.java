package com.ams.mapper;

import com.ams.dto.response.UserResponse;
import com.ams.entity.User;
import org.springframework.stereotype.Component;

/**
 * Maps between User entity and DTOs.
 * Centralized mapping keeps controllers and services clean.
 */
@Component
public class UserMapper {

    /**
     * Convert a User entity into a safe response DTO (excludes password).
     */
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
