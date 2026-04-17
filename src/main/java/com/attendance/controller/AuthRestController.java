package com.attendance.controller;

import com.attendance.dto.LoginRequest;
import com.attendance.dto.RegisterRequest;
import com.attendance.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for Authentication APIs.
 * Handles /api/auth/** endpoints.
 *
 * Test with Postman:
 *   POST http://localhost:8080/api/auth/login
 *   Body (JSON): { "email": "admin@company.com", "password": "admin123" }
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final EmployeeService employeeService;

    /**
     * POST /api/auth/login
     * Authenticates an employee using email + password.
     * Returns success message with role info.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            // Attempt authentication with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // If successful, return user info
            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "email", authentication.getName(),
                    "role", authentication.getAuthorities().iterator().next().getAuthority()
            ));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Invalid email or password"
            ));
        }
    }

    /**
     * POST /api/auth/register
     * Registers a new employee. (In production, restrict to ADMIN only)
     *
     * Body (JSON):
     * {
     *   "name": "John Doe",
     *   "email": "john@company.com",
     *   "password": "pass123",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(employeeService.registerEmployee(request));
    }
}