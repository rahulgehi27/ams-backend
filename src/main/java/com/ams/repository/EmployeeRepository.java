package com.ams.repository;

import com.ams.entity.Employee;
import com.ams.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data-access interface for {@link Employee} entities.
 * Uses Spring Data JPA — all queries are parameterized (no SQL injection risk).
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Search employees by name, email, or department with optional status filter.
     * When search is empty and status is null, returns all employees.
     */
    @Query("""
            SELECT e FROM Employee e
            WHERE (:search IS NULL OR :search = ''
                   OR LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(e.department) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:status IS NULL OR e.status = :status)
            """)
    Page<Employee> searchEmployees(
            @Param("search") String search,
            @Param("status") EmployeeStatus status,
            Pageable pageable);
}
