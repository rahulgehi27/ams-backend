package com.ams.dto.response;

import com.ams.entity.EmployeeStatus;

import java.time.Instant;
import java.util.List;

/**
 * DTO for returning employee information in API responses.
 */
public record EmployeeResponse(
        Long id,
        String name,
        String email,
        String department,
        String location,
        EmployeeStatus status,
        List<String> assignedAssetIds,
        Instant createdAt,
        Instant updatedAt
) {
}
