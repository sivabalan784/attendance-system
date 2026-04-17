package com.attendance.controller;

import com.attendance.dto.EmployeeResponse;
import com.attendance.dto.RegisterRequest;
import com.attendance.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Admin employee management APIs.
 * All endpoints require ADMIN role.
 *
 * Test with Postman:
 *   GET  /api/admin/employees
 *   GET  /api/admin/employees/{id}
 *   POST /api/admin/employees  (create new employee)
 */
@RestController
@RequestMapping("/api/admin/employees")
@PreAuthorize("hasRole('ADMIN')")   // All methods here require ADMIN role
@RequiredArgsConstructor
public class AdminRestController {

    private final EmployeeService employeeService;

    /**
     * GET /api/admin/employees
     * Returns list of all employees (without passwords).
     */
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    /**
     * GET /api/admin/employees/{id}
     * Returns a single employee by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    /**
     * POST /api/admin/employees
     * Creates a new employee (Admin only).
     *
     * Body (JSON):
     * {
     *   "name": "Jane Smith",
     *   "email": "jane@company.com",
     *   "password": "pass123",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(employeeService.registerEmployee(request));
    }
}