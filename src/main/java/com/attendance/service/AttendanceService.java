package com.attendance.service;

import com.attendance.dto.AttendanceResponse;
import com.attendance.dto.MonthlySummaryResponse;
import com.attendance.entity.Attendance;
import com.attendance.entity.Employee;
import com.attendance.exception.AlreadyCheckedInException;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for Attendance business logic.
 * Handles: check-in, check-out, history, monthly summary, admin reports.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    // ============================================================
    // EMPLOYEE OPERATIONS
    // ============================================================

    /**
     * Check-in an employee for today.
     *
     * Business Rules:
     * - Only one check-in allowed per day (AlreadyCheckedInException thrown otherwise)
     * - Creates a new Attendance record with status = INCOMPLETE
     *
     * @param employeeEmail - email of the logged-in employee
     */
    public AttendanceResponse checkIn(String employeeEmail) {
        Employee employee = employeeService.getEmployeeEntityByEmail(employeeEmail);
        LocalDate today = LocalDate.now();

        // Check if employee already checked in today
        Optional<Attendance> existing = attendanceRepository.findByEmployeeAndDate(employee, today);
        if (existing.isPresent()) {
            throw new AlreadyCheckedInException(
                    "You have already checked in today at " + existing.get().getCheckIn()
            );
        }

        // Create new attendance record
        Attendance attendance = Attendance.builder()
                .employee(employee)
                .date(today)
                .checkIn(LocalTime.now().truncatedTo(ChronoUnit.SECONDS)) // Round to seconds
                .status(Attendance.AttendanceStatus.INCOMPLETE) // Not complete until check-out
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        log.info("Employee {} checked in at {}", employee.getName(), saved.getCheckIn());

        return mapToResponse(saved);
    }

    /**
     * Check-out an employee for today.
     *
     * Business Rules:
     * - Employee must have checked in first (ResourceNotFoundException thrown otherwise)
     * - Cannot check-out twice (IllegalStateException thrown)
     * - Working hours are automatically calculated: checkOut - checkIn
     * - Status is updated to PRESENT
     *
     * @param employeeEmail - email of the logged-in employee
     */
    public AttendanceResponse checkOut(String employeeEmail) {
        Employee employee = employeeService.getEmployeeEntityByEmail(employeeEmail);
        LocalDate today = LocalDate.now();

        // Must have checked in first
        Attendance attendance = attendanceRepository.findByEmployeeAndDate(employee, today)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No check-in found for today. Please check-in first."
                ));

        // Cannot check-out twice
        if (attendance.getCheckOut() != null) {
            throw new IllegalStateException("You have already checked out today at " + attendance.getCheckOut());
        }

        // Record check-out time
        LocalTime checkOutTime = LocalTime.now().truncatedTo(ChronoUnit.SECONDS);
        attendance.setCheckOut(checkOutTime);

        // Calculate working hours (difference between check-in and check-out in hours)
        double hours = ChronoUnit.MINUTES.between(attendance.getCheckIn(), checkOutTime) / 60.0;
        attendance.setWorkingHours(Math.round(hours * 100.0) / 100.0); // Round to 2 decimal places

        // Update status to PRESENT (fully completed the day)
        attendance.setStatus(Attendance.AttendanceStatus.PRESENT);

        Attendance saved = attendanceRepository.save(attendance);
        log.info("Employee {} checked out at {}. Working hours: {}", employee.getName(), checkOutTime, saved.getWorkingHours());

        return mapToResponse(saved);
    }

    /**
     * Get today's attendance record for the logged-in employee.
     */
    public AttendanceResponse getTodayAttendance(String employeeEmail) {
        Employee employee = employeeService.getEmployeeEntityByEmail(employeeEmail);
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByEmployeeAndDate(employee, today)
                .orElseThrow(() -> new ResourceNotFoundException("No attendance record found for today."));

        return mapToResponse(attendance);
    }

    /**
     * Get full attendance history for the logged-in employee.
     */
    public List<AttendanceResponse> getMyHistory(String employeeEmail) {
        Employee employee = employeeService.getEmployeeEntityByEmail(employeeEmail);
        return attendanceRepository.findByEmployeeOrderByDateDesc(employee)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get monthly summary for the logged-in employee.
     * Shows: total days present, total days incomplete, total hours worked.
     *
     * @param employeeEmail - logged-in employee
     * @param month - 1-12
     * @param year  - e.g., 2024
     */
    public MonthlySummaryResponse getMonthlySummary(String employeeEmail, int month, int year) {
        Employee employee = employeeService.getEmployeeEntityByEmail(employeeEmail);

        List<Attendance> records = attendanceRepository
                .findByEmployeeAndMonthAndYear(employee, year, month);

        // Count days with PRESENT status
        long daysPresent = records.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT)
                .count();

        // Count days with INCOMPLETE status (checked in but not out)
        long daysIncomplete = records.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.INCOMPLETE)
                .count();

        // Sum of working hours (only PRESENT records have hours)
        double totalHours = records.stream()
                .filter(a -> a.getWorkingHours() != null)
                .mapToDouble(Attendance::getWorkingHours)
                .sum();

        return MonthlySummaryResponse.builder()
                .employeeName(employee.getName())
                .month(month)
                .year(year)
                .totalDaysPresent(daysPresent)
                .totalDaysIncomplete(daysIncomplete)
                .totalHoursWorked(Math.round(totalHours * 100.0) / 100.0)
                .build();
    }

    // ============================================================
    // ADMIN OPERATIONS
    // ============================================================

    /**
     * Get all attendance records for a specific date (Admin daily report).
     *
     * @param date - the date to query (format: YYYY-MM-DD)
     */
    public List<AttendanceResponse> getDailyReport(LocalDate date) {
        return attendanceRepository.findByDate(date)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all attendance records for a specific month/year (Admin monthly report).
     */
    public List<AttendanceResponse> getMonthlyReport(int month, int year) {
        return attendanceRepository.findByMonthAndYear(year, month)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // MAPPER
    // ============================================================

    /**
     * Convert Attendance entity → AttendanceResponse DTO.
     */
    public AttendanceResponse mapToResponse(Attendance attendance) {
        return AttendanceResponse.builder()
                .id(attendance.getId())
                .employeeName(attendance.getEmployee().getName())
                .employeeEmail(attendance.getEmployee().getEmail())
                .date(attendance.getDate())
                .checkIn(attendance.getCheckIn())
                .checkOut(attendance.getCheckOut())
                .workingHours(attendance.getWorkingHours())
                .status(attendance.getStatus().name())
                .build();
    }
}