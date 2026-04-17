package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Attendance database operations.
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    /**
     * Find today's attendance record for a specific employee.
     * Used to prevent duplicate check-ins and to allow check-out.
     */
    Optional<Attendance> findByEmployeeAndDate(Employee employee, LocalDate date);

    /**
     * Find all attendance records for a specific employee (history).
     * Ordered by most recent date first.
     */
    List<Attendance> findByEmployeeOrderByDateDesc(Employee employee);

    /**
     * Find attendance records for an employee within a date range.
     * Used for monthly reports.
     */
    List<Attendance> findByEmployeeAndDateBetweenOrderByDateDesc(
            Employee employee, LocalDate startDate, LocalDate endDate);

    /**
     * Find all attendance records for a specific date (Admin: daily report).
     */
    List<Attendance> findByDate(LocalDate date);

    /**
     * Find all attendance records for a specific month and year (Admin: monthly report).
     * Uses YEAR() and MONTH() MySQL functions via JPQL.
     */
    @Query("SELECT a FROM Attendance a WHERE YEAR(a.date) = :year AND MONTH(a.date) = :month ORDER BY a.date DESC")
    List<Attendance> findByMonthAndYear(@Param("year") int year, @Param("month") int month);

    /**
     * Find attendance for a specific employee in a given month and year.
     */
    @Query("SELECT a FROM Attendance a WHERE a.employee = :employee AND YEAR(a.date) = :year AND MONTH(a.date) = :month")
    List<Attendance> findByEmployeeAndMonthAndYear(
            @Param("employee") Employee employee,
            @Param("year") int year,
            @Param("month") int month);
}