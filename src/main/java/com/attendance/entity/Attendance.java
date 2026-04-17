package com.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entity representing a daily attendance record.
 * Maps to the 'attendance' table in MySQL.
 * One record per employee per day.
 */
@Entity
@Table(name = "attendance",
        uniqueConstraints = {
                // Ensures one record per employee per day
                @UniqueConstraint(columnNames = {"employee_id", "date"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many attendance records belong to one employee
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private LocalDate date; // The date of attendance (e.g., 2024-01-15)

    @Column(name = "check_in")
    private LocalTime checkIn; // Time of check-in (e.g., 09:00:00)

    @Column(name = "check_out")
    private LocalTime checkOut; // Time of check-out (e.g., 18:00:00)

    @Column(name = "working_hours")
    private Double workingHours; // Calculated: checkOut - checkIn in hours

    @Enumerated(EnumType.STRING)
    private AttendanceStatus status; // PRESENT, ABSENT, INCOMPLETE

    /**
     * Status of the attendance record.
     * PRESENT    -> checked in and checked out
     * INCOMPLETE -> checked in but NOT checked out
     * ABSENT     -> no check-in for the day (set by admin/scheduler)
     */
    public enum AttendanceStatus {
        PRESENT,
        INCOMPLETE,
        ABSENT
    }
}