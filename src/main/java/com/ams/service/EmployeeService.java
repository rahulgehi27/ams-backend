package com.ams.service;

import com.ams.dto.request.AssignAssetsRequest;
import com.ams.dto.request.CreateEmployeeRequest;
import com.ams.dto.request.UpdateEmployeeRequest;
import com.ams.dto.response.AssetAssignmentResponse;
import com.ams.dto.response.EmployeeResponse;
import com.ams.entity.AssetAssignment;
import com.ams.entity.AssignmentStatus;
import com.ams.entity.Employee;
import com.ams.entity.EmployeeStatus;
import com.ams.exception.BusinessException;
import com.ams.exception.ResourceNotFoundException;
import com.ams.mapper.EmployeeMapper;
import com.ams.repository.AssetAssignmentRepository;
import com.ams.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for the Employee module.
 * Manages employees and their asset assignments.
 */
@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final AssetAssignmentRepository assetAssignmentRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeRepository employeeRepository,
                           AssetAssignmentRepository assetAssignmentRepository,
                           EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.assetAssignmentRepository = assetAssignmentRepository;
        this.employeeMapper = employeeMapper;
    }

    // ── Employee CRUD ──────────────────────────────────────────────

    /**
     * List employees with search, status filter, and pagination.
     * Frontend sends 1-based page numbers; Spring Data uses 0-based.
     */
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> listEmployees(int page, int limit, String search, String status) {
        EmployeeStatus employeeStatus = parseStatus(status);

        PageRequest pageRequest = PageRequest.of(
                Math.max(page - 1, 0),
                limit,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return employeeRepository.searchEmployees(search, employeeStatus, pageRequest)
                .map(employeeMapper::toResponse);
    }

    /**
     * Get a single employee by ID.
     */
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        return employeeMapper.toResponse(employee);
    }

    /**
     * Create a new employee.
     */
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException(
                    "Employee with email '" + request.email() + "' already exists");
        }

        Employee employee = new Employee(
                request.name(),
                request.email(),
                request.department(),
                request.location());

        employee = employeeRepository.save(employee);
        log.info("Created employee {} with email {}", employee.getId(), employee.getEmail());
        return employeeMapper.toResponse(employee);
    }

    /**
     * Update an existing employee.
     */
    @Transactional
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request) {
        Employee employee = findEmployeeOrThrow(id);

        // If email changed, verify the new email is not already taken
        if (!employee.getEmail().equals(request.email())
                && employeeRepository.existsByEmail(request.email())) {
            throw new BusinessException(
                    "Employee with email '" + request.email() + "' already exists");
        }

        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setLocation(request.location());

        employee = employeeRepository.save(employee);
        log.info("Updated employee {}", employee.getId());
        return employeeMapper.toResponse(employee);
    }

    /**
     * Deactivate an employee and auto-return all currently assigned assets.
     */
    @Transactional
    public EmployeeResponse deactivateEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);

        if (employee.getStatus() == EmployeeStatus.INACTIVE) {
            throw new BusinessException("Employee is already inactive", HttpStatus.BAD_REQUEST);
        }

        employee.setStatus(EmployeeStatus.INACTIVE);

        // Auto-return all active asset assignments
        List<AssetAssignment> activeAssignments = assetAssignmentRepository
                .findByEmployeeIdAndStatus(id, AssignmentStatus.ASSIGNED);

        Instant now = Instant.now();
        for (AssetAssignment assignment : activeAssignments) {
            assignment.setStatus(AssignmentStatus.RETURNED);
            assignment.setReturnedAt(now);
        }
        assetAssignmentRepository.saveAll(activeAssignments);

        employee = employeeRepository.save(employee);
        log.info("Deactivated employee {} and returned {} assets",
                id, activeAssignments.size());
        return employeeMapper.toResponse(employee);
    }

    // ── Asset Assignment ──────────────────────────────────────────────

    /**
     * Assign one or more assets to an employee.
     */
    @Transactional
    public List<AssetAssignmentResponse> assignAssets(Long employeeId, AssignAssetsRequest request) {
        Employee employee = findEmployeeOrThrow(employeeId);

        if (employee.getStatus() == EmployeeStatus.INACTIVE) {
            throw new BusinessException(
                    "Cannot assign assets to an inactive employee", HttpStatus.BAD_REQUEST);
        }

        List<AssetAssignment> newAssignments = new ArrayList<>();
        for (String assetId : request.assetIds()) {
            // Skip if already assigned to this employee
            boolean alreadyAssigned = assetAssignmentRepository
                    .findByEmployeeIdAndAssetIdAndStatus(employeeId, assetId, AssignmentStatus.ASSIGNED)
                    .isPresent();

            if (alreadyAssigned) {
                log.warn("Asset {} is already assigned to employee {}, skipping", assetId, employeeId);
                continue;
            }

            AssetAssignment assignment = new AssetAssignment(employee, assetId);
            newAssignments.add(assignment);
        }

        if (newAssignments.isEmpty()) {
            throw new BusinessException(
                    "All requested assets are already assigned to this employee",
                    HttpStatus.BAD_REQUEST);
        }

        List<AssetAssignment> saved = assetAssignmentRepository.saveAll(newAssignments);
        log.info("Assigned {} assets to employee {}", saved.size(), employeeId);

        return saved.stream()
                .map(employeeMapper::toAssetAssignmentResponse)
                .toList();
    }

    /**
     * Remove (return) a specific asset assignment from an employee.
     */
    @Transactional
    public void removeAssetAssignment(Long employeeId, String assetId) {
        // Verify employee exists
        findEmployeeOrThrow(employeeId);

        AssetAssignment assignment = assetAssignmentRepository
                .findByEmployeeIdAndAssetIdAndStatus(employeeId, assetId, AssignmentStatus.ASSIGNED)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "AssetAssignment", "assetId", assetId));

        assignment.setStatus(AssignmentStatus.RETURNED);
        assignment.setReturnedAt(Instant.now());
        assetAssignmentRepository.save(assignment);

        log.info("Returned asset {} from employee {}", assetId, employeeId);
    }

    /**
     * Get full asset assignment history for an employee.
     */
    @Transactional(readOnly = true)
    public List<AssetAssignmentResponse> getAssetHistory(Long employeeId) {
        // Verify employee exists
        findEmployeeOrThrow(employeeId);

        return assetAssignmentRepository.findByEmployeeIdOrderByAssignedAtDesc(employeeId)
                .stream()
                .map(employeeMapper::toAssetAssignmentResponse)
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    /**
     * Parse status string to enum; returns null if blank or invalid (meaning "all statuses").
     */
    private EmployeeStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return EmployeeStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.debug("Invalid employee status filter '{}', ignoring", status);
            return null;
        }
    }
}
