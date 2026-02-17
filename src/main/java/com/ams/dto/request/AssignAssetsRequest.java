package com.ams.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Request DTO for assigning one or more assets to an employee.
 */
public record AssignAssetsRequest(
        @NotEmpty(message = "At least one asset ID is required")
        List<String> assetIds
) {
}
