package com.ams.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * JPA entity representing an asset assignment to an employee.
 * Tracks both current assignments and historical returns.
 */
@Entity
@Table(name = "asset_assignments")
public class AssetAssignment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "asset_id", nullable = false)
    private String assetId;

    @Column(nullable = false, updatable = false)
    private Instant assignedAt;

    private Instant returnedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

    // ── Constructors ──────────────────────────────────────────────

    protected AssetAssignment() {
        // JPA requires a no-arg constructor
    }

    public AssetAssignment(Employee employee, String assetId) {
        this.employee = employee;
        this.assetId = assetId;
    }

    // ── Lifecycle ──────────────────────────────────────────────

    @Override
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (this.assignedAt == null) {
            this.assignedAt = Instant.now();
        }
    }

    // ── Getters & Setters ──────────────────────────────────────────

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(Instant returnedAt) {
        this.returnedAt = returnedAt;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }
}
