package com.ams.mapper;

import com.ams.dto.response.AssetAssignmentResponse;
import com.ams.dto.response.EmployeeResponse;
import com.ams.entity.AssetAssignment;
import com.ams.entity.AssignmentStatus;
import com.ams.entity.Employee;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps between Employee/AssetAssignment entities and DTOs.
 * Centralized mapping keeps controllers and services clean.
 */
@Component
public class EmployeeMapper {

    /**
     * Convert an Employee entity into a response DTO.
     * Includes only currently-assigned asset IDs.
     */
    public EmployeeResponse toResponse(Employee employee) {
        List<String> assignedAssetIds = employee.getAssetAssignments().stream()
                .filter(a -> a.getStatus() == AssignmentStatus.ASSIGNED)
                .map(AssetAssignment::getAssetId)
                .toList();

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getLocation(),
                employee.getStatus(),
                assignedAssetIds,
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }

    /**
     * Convert an AssetAssignment entity into a response DTO.
     */
    public AssetAssignmentResponse toAssetAssignmentResponse(AssetAssignment assignment) {
        return new AssetAssignmentResponse(
                assignment.getId(),
                assignment.getAssetId(),
                assignment.getStatus(),
                assignment.getAssignedAt(),
                assignment.getReturnedAt()
        );
    }
}
