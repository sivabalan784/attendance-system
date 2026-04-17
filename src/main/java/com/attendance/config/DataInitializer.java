package com.attendance.config;

import com.attendance.entity.Employee;
import com.attendance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataInitializer seeds the database with default accounts on startup.
 * Runs once when the application starts (CommandLineRunner).
 *
 * Default Credentials:
 *   ADMIN    → admin@company.com  / admin123
 *   EMPLOYEE → john@company.com   / emp123
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // Create default ADMIN if not exists
        if (!employeeRepository.existsByEmail("admin@company.com")) {
            Employee admin = Employee.builder()
                    .name("System Admin")
                    .email("admin@company.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Employee.Role.ADMIN)
                    .build();
            employeeRepository.save(admin);
            log.info("✅ Default ADMIN created → admin@company.com / admin123");
        }

        // Create a sample EMPLOYEE if not exists
        if (!employeeRepository.existsByEmail("john@company.com")) {
            Employee emp = Employee.builder()
                    .name("John Doe")
                    .email("john@company.com")
                    .password(passwordEncoder.encode("emp123"))
                    .role(Employee.Role.EMPLOYEE)
                    .build();
            employeeRepository.save(emp);
            log.info("✅ Sample EMPLOYEE created → john@company.com / emp123");
        }

        // Create a second sample EMPLOYEE
        if (!employeeRepository.existsByEmail("jane@company.com")) {
            Employee emp2 = Employee.builder()
                    .name("Jane Smith")
                    .email("jane@company.com")
                    .password(passwordEncoder.encode("emp123"))
                    .role(Employee.Role.EMPLOYEE)
                    .build();
            employeeRepository.save(emp2);
            log.info("✅ Sample EMPLOYEE created → jane@company.com / emp123");
        }
    }
}