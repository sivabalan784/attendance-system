package com.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing an Employee.
 * Maps to the 'employees' table in MySQL.
 */
@Entity
@Table(name = "employees")
@Data                    // Lombok: generates getters, setters, toString, equals, hashCode
@NoArgsConstructor       // Lombok: generates no-arg constructor
@AllArgsConstructor      // Lombok: generates all-args constructor
@Builder                 // Lombok: enables Builder pattern
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment ID
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true) // Email must be unique
    private String email;

    @Column(nullable = false)
    private String password; // Will be stored as BCrypt hash

    @Enumerated(EnumType.STRING) // Store role as string ("ADMIN" / "EMPLOYEE")
    @Column(nullable = false)
    private Role role;

    /**
     * Enum for role-based access control.
     * ADMIN  -> can view all employees, reports
     * EMPLOYEE -> can check-in, check-out, view own records
     */
    public enum Role {
        ADMIN,
        EMPLOYEE
    }
}