package com.ams.repository;

import com.ams.entity.AssetAssignment;
import com.ams.entity.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data-access interface for {@link AssetAssignment} entities.
 * Uses Spring Data JPA — all queries are parameterized (no SQL injection risk).
 */
@Repository
public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {

    /**
     * Find all assignments (both active and returned) for an employee — used for history.
     */
    List<AssetAssignment> findByEmployeeIdOrderByAssignedAtDesc(Long employeeId);

    /**
     * Find assignments with a specific status for an employee.
     */
    List<AssetAssignment> findByEmployeeIdAndStatus(Long employeeId, AssignmentStatus status);

    /**
     * Find a specific active assignment for an employee and asset.
     */
    Optional<AssetAssignment> findByEmployeeIdAndAssetIdAndStatus(
            Long employeeId, String assetId, AssignmentStatus status);
}
