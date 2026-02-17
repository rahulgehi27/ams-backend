package com.ams.dto.response;

import com.ams.entity.AssignmentStatus;

import java.time.Instant;

/**
 * DTO for returning asset assignment information in API responses.
 */
public record AssetAssignmentResponse(
        Long id,
        String assetId,
        AssignmentStatus status,
        Instant assignedAt,
        Instant returnedAt
) {
}
