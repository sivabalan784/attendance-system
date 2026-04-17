package com.attendance.service;

import com.attendance.dto.EmployeeResponse;
import com.attendance.dto.RegisterRequest;
import com.attendance.entity.Employee;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Employee business logic.
 * Handles registration, fetching employees, etc.
 */
@Service
@RequiredArgsConstructor
@Slf4j // Lombok: enables log.info(), log.debug(), etc.
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new employee.
     * Only ADMIN can do this (enforced at controller level).
     * Password is hashed with BCrypt before saving.
     */
    public EmployeeResponse registerEmployee(RegisterRequest request) {
        // Check for duplicate email
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email already registered: " + request.getEmail());
        }

        // Build employee entity
        Employee employee = Employee.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Hash password!
                .role(Employee.Role.valueOf(request.getRole().toUpperCase()))
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("New employee registered: {} ({})", saved.getName(), saved.getRole());

        return mapToResponse(saved);
    }

    /**
     * Get all employees (Admin feature).
     */
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific employee by ID.
     */
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return mapToResponse(employee);
    }

    /**
     * Get employee entity by email (used internally by attendance service).
     */
    public Employee getEmployeeEntityByEmail(String email) {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + email));
    }

    /**
     * Convert Employee entity → EmployeeResponse DTO.
     * Never expose password in responses!
     */
    public EmployeeResponse mapToResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .role(employee.getRole().name())
                .build();
    }
}