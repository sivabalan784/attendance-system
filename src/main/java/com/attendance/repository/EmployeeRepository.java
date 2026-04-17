package com.attendance.repository;

import com.attendance.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Employee database operations.
 * JpaRepository provides built-in CRUD methods.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find employee by email (used for login authentication).
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Check if email already exists (used during registration).
     */
    boolean existsByEmail(String email);
}