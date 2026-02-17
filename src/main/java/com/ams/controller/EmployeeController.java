package com.ams.controller;

import com.ams.dto.request.AssignAssetsRequest;
import com.ams.dto.request.CreateEmployeeRequest;
import com.ams.dto.request.UpdateEmployeeRequest;
import com.ams.dto.response.ApiResponse;
import com.ams.dto.response.AssetAssignmentResponse;
import com.ams.dto.response.EmployeeResponse;
import com.ams.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for the Employee module.
 * Thin API layer — all business logic is delegated to {@link EmployeeService}.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // ── Employee CRUD ──────────────────────────────────────────────

    /**
     * List employees with optional search, status filter, and pagination.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> listEmployees(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String status) {

        Page<EmployeeResponse> result = employeeService.listEmployees(page, limit, search, status);

        ApiResponse<List<EmployeeResponse>> response = new ApiResponse<>(
                result.getContent(), "OK", result.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Get a single employee by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployee(@PathVariable Long id) {
        EmployeeResponse employee = employeeService.getEmployee(id);
        return ResponseEntity.ok(new ApiResponse<>(employee, "OK"));
    }

    /**
     * Create a new employee.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody CreateEmployeeRequest request) {

        EmployeeResponse employee = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(employee, "Employee created successfully"));
    }

    /**
     * Update an existing employee.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {

        EmployeeResponse employee = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(new ApiResponse<>(employee, "Employee updated successfully"));
    }

    /**
     * Deactivate an employee and auto-return all assigned assets.
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<EmployeeResponse>> deactivateEmployee(@PathVariable Long id) {
        EmployeeResponse employee = employeeService.deactivateEmployee(id);
        return ResponseEntity.ok(new ApiResponse<>(employee, "Employee deactivated successfully"));
    }

    // ── Asset Assignment ──────────────────────────────────────────────

    /**
     * Assign one or more assets to an employee.
     */
    @PostMapping("/{id}/assign-assets")
    public ResponseEntity<ApiResponse<List<AssetAssignmentResponse>>> assignAssets(
            @PathVariable Long id,
            @Valid @RequestBody AssignAssetsRequest request) {

        List<AssetAssignmentResponse> assignments = employeeService.assignAssets(id, request);
        return ResponseEntity.ok(new ApiResponse<>(assignments, "Assets assigned successfully"));
    }

    /**
     * Remove (return) a specific asset assignment from an employee.
     */
    @DeleteMapping("/{id}/assets/{assetId}")
    public ResponseEntity<Void> removeAssetAssignment(
            @PathVariable Long id,
            @PathVariable String assetId) {

        employeeService.removeAssetAssignment(id, assetId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get asset assignment history for an employee.
     */
    @GetMapping("/{id}/assets/history")
    public ResponseEntity<ApiResponse<List<AssetAssignmentResponse>>> getAssetHistory(
            @PathVariable Long id) {

        List<AssetAssignmentResponse> history = employeeService.getAssetHistory(id);
        return ResponseEntity.ok(new ApiResponse<>(history, "OK"));
    }
}
